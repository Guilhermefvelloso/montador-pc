package com.montadorpc.conta;

import java.util.Locale;
import java.util.Optional;

import com.montadorpc.conta.Codigos.Pedido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.web.server.ResponseStatusException;

/** Entrar, criar a conta e recuperar a senha. Com ou sem conta, a resposta e o caminho são os mesmos. */
@Service
public class ContaService {

    private static final Logger LOG = LoggerFactory.getLogger(ContaService.class);

    private final UsuarioRepository usuarios;
    private final ContasNoBanco contas;
    private final PasswordEncoder senhas;
    private final ExameDaSenha exame;
    private final AuthenticationManager autenticador;
    private final LimiteDeTentativas tentativas;
    private final LimiteDeEnvios envios;
    private final Codigos codigos;
    private final Carteiro carteiro;
    private final TransactionOperations transacao;

    ContaService(UsuarioRepository usuarios, ContasNoBanco contas, PasswordEncoder senhas, ExameDaSenha exame,
                 AuthenticationManager autenticador, LimiteDeTentativas tentativas, LimiteDeEnvios envios,
                 Codigos codigos, Carteiro carteiro, TransactionOperations transacao) {
        this.usuarios = usuarios;
        this.contas = contas;
        this.senhas = senhas;
        this.exame = exame;
        this.autenticador = autenticador;
        this.tentativas = tentativas;
        this.envios = envios;
        this.codigos = codigos;
        this.carteiro = carteiro;
        this.transacao = transacao;
    }

    static String normalizar(String email) {
        return email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }

    /** Quem mostra a tela, de onde veio e o código que já tinha pedido. */
    record Navegador(String endereco, String codigo) {
    }

    /** O login deu certo ou falta confirmar o e-mail: só um dos dois vem preenchido. */
    record Entrada(Authentication pessoa, Pedido codigo) {
    }

    /** Falso no site publicado sem as variáveis do e-mail. Sem elas ninguém cria conta: a confirmação nunca é pulada. */
    boolean cadastroAberto() {
        return carteiro.disponivel();
    }

    /** Guarda o cadastro e manda o código. A conta só nasce em {@link #confirmar}. */
    Pedido pedirCadastro(CadastroRequest pedido, Navegador navegador) {
        exigirCorreio("Criar conta está indisponível no momento. O resto do site continua funcionando.");
        exame.conferir(pedido.senha(), pedido.nome(), pedido.email());
        return mandar(ParaQue.CADASTRO, pedido.email(), pedido.nome(), senhas.encode(pedido.senha()), null, navegador);
    }

    /** Sem conta, um código de mentira fica guardado, e o e-mail conta para o dono da caixa o que houve. */
    Pedido pedirSenhaNova(RecuperacaoRequest pedido, Navegador navegador) {
        exigirCorreio("Recuperar a senha está indisponível no momento. O resto do site continua funcionando.");
        Optional<Usuario> usuario = usuarios.findByEmail(pedido.email());
        return mandar(ParaQue.SENHA, pedido.email(), usuario.map(Usuario::getNome).orElse(null), null,
                usuario.map(Usuario::getId).orElse(null), navegador);
    }

    /** Erra do mesmo jeito, e no mesmo tempo, com senha errada ou e-mail sem conta. */
    Entrada entrar(EntradaRequest pedido, Navegador navegador) {
        Authentication pessoa = conferir(normalizar(pedido.email()), pedido.senha());
        Usuario usuario = usuarios.findById(((ContaLogada) pessoa.getPrincipal()).getId()).orElseThrow();
        if (usuario.isEmailConfirmado()) {
            return new Entrada(pessoa, null);
        }
        exigirCorreio("Falta confirmar o e-mail desta conta, e o envio está indisponível no momento.");
        return new Entrada(null, mandar(ParaQue.LOGIN, usuario.getEmail(), usuario.getNome(), null, usuario.getId(),
                navegador));
    }

    Optional<Pedido> emAndamento(String id) {
        return codigos.achar(id);
    }

    CodigoResponse mostrar(Pedido pedido) {
        return new CodigoResponse(pedido.para().name(), Codigos.mascarar(pedido.email()), codigos.reenviarEm(pedido));
    }

    /** O código novo invalida o anterior. */
    Pedido reenviar(Navegador navegador) {
        Pedido pedido = codigos.achar(navegador.codigo()).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Este navegador não tem um código em andamento. Comece de novo."));
        exigirCorreio("O envio de e-mails está indisponível no momento.");
        envios.contarCodigo(pedido.para(), pedido.email(), navegador.endereco());
        Optional<String> codigo = codigoPara(pedido);
        codigos.renovar(pedido, codigo);
        entregar(pedido, codigo);
        return codigos.achar(pedido.id()).orElseThrow();
    }

    void desistir(String id) {
        codigos.esquecer(id);
    }

    /** O código certo cria a conta, ou confirma a antiga, e devolve a pessoa já autenticada. */
    Authentication confirmar(String id, String codigo) {
        Pedido pedido = codigos.conferir(id, codigo, ParaQue.CADASTRO, ParaQue.LOGIN);
        try {
            transacao.executeWithoutResult(t -> {
                codigos.gastar(pedido);
                if (pedido.para() == ParaQue.CADASTRO) {
                    contas.criar(pedido.nome(), pedido.email(), pedido.senhaHash());
                } else {
                    contas.confirmarEmail(pedido.usuarioId());
                }
            });
        } catch (DuplicateKeyException e) { // a mesma pessoa terminou o cadastro em outro navegador
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "A conta deste e-mail já foi criada. Entre com a senha dela.");
        }
        envios.liberarEspera(pedido.para(), pedido.email());
        return autenticar(usuarios.findByEmail(pedido.email()).orElseThrow());
    }

    /** O código provou que o e-mail é da pessoa. Quem estava na conta, com a senha antiga, sai. */
    Usuario trocarSenhaEsquecida(String id, SenhaNovaRequest novo) {
        Pedido pedido = codigos.conferir(id, novo.codigo(), ParaQue.SENHA);
        Usuario usuario = usuarios.findById(pedido.usuarioId()).orElseThrow();
        exame.conferir(novo.senha(), usuario.getNome(), usuario.getEmail());
        String senhaHash = senhas.encode(novo.senha());
        transacao.executeWithoutResult(t -> {
            codigos.gastar(pedido);
            contas.trocarSenha(usuario.getId(), senhaHash);
            contas.confirmarEmail(usuario.getId());
            codigos.esquecerDaConta(usuario.getId());
        });
        tentativas.zerar(usuario.getEmail());
        avisar(Cartas.senhaTrocada(usuario.getEmail(), usuario.getNome()));
        return usuario;
    }

    /** As montagens salvas vão junto, pelo ON DELETE CASCADE do banco. */
    void apagar(ContaLogada conta, ExclusaoRequest pedido) {
        conferirDeNovo(conta, pedido.senha());
        usuarios.deleteById(conta.getId());
    }

    /** A conta da sessão, se ela ainda existir: pode ter sido apagada em outro navegador. */
    Optional<Usuario> atual(ContaLogada conta) {
        return Optional.ofNullable(conta).flatMap(c -> usuarios.findById(c.getId()));
    }

    /** A senha de quem já entrou, pedida outra vez antes de algo que não tem volta. */
    private void conferirDeNovo(ContaLogada conta, String senha) {
        try {
            conferir(conta.getUsername(), senha);
        } catch (BadCredentialsException e) {
            throw new CampoInvalidoException(HttpStatus.UNPROCESSABLE_CONTENT, "senha", "A senha não confere.");
        }
    }

    private Authentication conferir(String email, String senha) {
        tentativas.contar(email);
        Authentication pessoa = autenticador.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(email, senha));
        tentativas.zerar(email);
        return pessoa;
    }

    /** Para quem provou quem é pelo código, e não pela senha. O hash não vai para a sessão. */
    private static Authentication autenticar(Usuario usuario) {
        ContaLogada conta = new ContaLogada(usuario);
        conta.eraseCredentials();
        return UsernamePasswordAuthenticationToken.authenticated(conta, null, conta.getAuthorities());
    }

    private Pedido mandar(ParaQue para, String email, String nome, String senhaHash, Long usuarioId,
                          Navegador navegador) {
        Optional<Pedido> anterior = codigos.achar(navegador.codigo());
        Optional<Pedido> mesmo = anterior.filter(p -> p.para() == para && p.email().equals(email)
                && codigos.aindaVale(p) && codigos.reenviarEm(p) > 0);
        if (mesmo.isPresent()) { // fechou a tela do código e voltou logo depois
            codigos.corrigir(mesmo.get(), nome, senhaHash);
            return mesmo.get();
        }
        envios.contarCodigo(para, email, navegador.endereco());
        Optional<String> codigo = codigoPara(para, email, usuarioId);
        Pedido novo = codigos.guardar(para, email, nome, senhaHash, usuarioId, codigo);
        try {
            entregar(novo, codigo);
        } catch (SemCorreioException e) {
            codigos.esquecer(novo.id());
            throw e;
        }
        anterior.ifPresent(p -> codigos.esquecer(p.id()));
        return novo;
    }

    private Optional<String> codigoPara(Pedido pedido) {
        return codigoPara(pedido.para(), pedido.email(), pedido.usuarioId());
    }

    /** Vazio quando não há o que confirmar: e-mail que já tem conta no cadastro, ou que não tem na recuperação. */
    private Optional<String> codigoPara(ParaQue para, String email, Long usuarioId) {
        boolean temConta = usuarios.existsByEmail(email);
        boolean vale = switch (para) {
            case CADASTRO, EMAIL -> !temConta;
            case LOGIN, SENHA -> usuarioId != null;
        };
        return vale ? Optional.of(codigos.sortear()) : Optional.empty();
    }

    private void entregar(Pedido pedido, Optional<String> codigo) {
        Carta carta = codigo.map(c -> Cartas.comCodigo(pedido.para(), pedido.email(), pedido.nome(), c))
                .orElseGet(() -> pedido.para() == ParaQue.SENHA
                        ? Cartas.semConta(pedido.email()) : Cartas.jaTemConta(pedido.email()));
        try {
            carteiro.entregar(carta);
        } catch (SemCorreioException e) {
            envios.liberarEspera(pedido.para(), pedido.email());
            throw e;
        }
    }

    /** Um aviso que não sai não desfaz o que a pessoa já fez. */
    private void avisar(Carta carta) {
        try {
            envios.contarAviso(carta.para());
            carteiro.entregar(carta);
        } catch (SemCorreioException | MuitasTentativasException e) {
            LOG.warn("Um aviso de segurança não saiu para {}", Codigos.mascarar(carta.para()));
        }
    }

    private void exigirCorreio(String recado) {
        if (!carteiro.disponivel()) {
            throw new SemCorreioException(recado);
        }
    }
}

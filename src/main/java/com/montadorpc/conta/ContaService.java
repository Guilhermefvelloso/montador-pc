package com.montadorpc.conta;

import java.util.Locale;
import java.util.Optional;

import com.montadorpc.conta.Codigos.Pedido;
import com.montadorpc.conta.Correspondencia.Navegador;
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

    private final UsuarioRepository usuarios;
    private final ContasNoBanco contas;
    private final PasswordEncoder senhas;
    private final ExameDaSenha exame;
    private final AuthenticationManager autenticador;
    private final LimiteDeTentativas tentativas;
    private final LimiteDeEnvios envios;
    private final Codigos codigos;
    private final Correspondencia correspondencia;
    private final TransactionOperations transacao;

    ContaService(UsuarioRepository usuarios, ContasNoBanco contas, PasswordEncoder senhas, ExameDaSenha exame,
                 AuthenticationManager autenticador, LimiteDeTentativas tentativas, LimiteDeEnvios envios,
                 Codigos codigos, Correspondencia correspondencia, TransactionOperations transacao) {
        this.usuarios = usuarios;
        this.contas = contas;
        this.senhas = senhas;
        this.exame = exame;
        this.autenticador = autenticador;
        this.tentativas = tentativas;
        this.envios = envios;
        this.codigos = codigos;
        this.correspondencia = correspondencia;
        this.transacao = transacao;
    }

    static String normalizar(String email) {
        return email == null ? null : email.strip().toLowerCase(Locale.ROOT);
    }

    /** O login deu certo ou falta confirmar o e-mail: só um dos dois vem preenchido. */
    record Entrada(Authentication pessoa, Pedido codigo) {
    }

    /** Falso no site publicado sem as variáveis do e-mail. Sem elas ninguém cria conta: a confirmação nunca é pulada. */
    boolean cadastroAberto() {
        return correspondencia.disponivel();
    }

    /** Guarda o cadastro e manda o código. A conta só nasce em {@link #confirmar}. */
    Pedido pedirCadastro(CadastroRequest pedido, Navegador navegador) {
        correspondencia.exigir("Criar conta está indisponível no momento. O resto do site continua funcionando.");
        exame.conferir(pedido.senha(), pedido.nome(), pedido.email());
        return correspondencia.mandar(ParaQue.CADASTRO, pedido.email(), pedido.nome(), senhas.encode(pedido.senha()),
                null, navegador);
    }

    /** Sem conta, um código de mentira fica guardado, e o e-mail conta para o dono da caixa o que houve. */
    Pedido pedirSenhaNova(RecuperacaoRequest pedido, Navegador navegador) {
        correspondencia.exigir("Recuperar a senha está indisponível no momento. O resto do site continua funcionando.");
        Optional<Usuario> usuario = usuarios.findByEmail(pedido.email());
        return correspondencia.mandar(ParaQue.SENHA, pedido.email(), usuario.map(Usuario::getNome).orElse(null), null,
                usuario.map(Usuario::getId).orElse(null), navegador);
    }

    /** Erra do mesmo jeito, e no mesmo tempo, com senha errada ou e-mail sem conta. */
    Entrada entrar(EntradaRequest pedido, Navegador navegador) {
        Authentication pessoa = conferir(normalizar(pedido.email()), pedido.senha());
        Usuario usuario = usuarios.findById(((ContaLogada) pessoa.getPrincipal()).getId()).orElseThrow();
        if (usuario.isEmailConfirmado()) {
            return new Entrada(pessoa, null);
        }
        correspondencia.exigir("Falta confirmar o e-mail desta conta, e o envio está indisponível no momento.");
        return new Entrada(null, correspondencia.mandar(ParaQue.LOGIN, usuario.getEmail(), usuario.getNome(), null,
                usuario.getId(), navegador));
    }

    Optional<Pedido> emAndamento(String id) {
        return codigos.achar(id);
    }

    CodigoResponse mostrar(Pedido pedido) {
        return new CodigoResponse(pedido.para().name(), Codigos.mascarar(pedido.email()), codigos.reenviarEm(pedido));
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
        correspondencia.avisar(Cartas.senhaTrocada(usuario.getEmail(), usuario.getNome()));
        return usuario;
    }

    /** A conta da sessão, se ela ainda existir: pode ter sido apagada em outro navegador. */
    Optional<Usuario> atual(ContaLogada conta) {
        return Optional.ofNullable(conta).flatMap(c -> usuarios.findById(c.getId()));
    }

    /** A senha de quem já entrou, pedida outra vez antes de algo que não tem volta. */
    void conferirDeNovo(ContaLogada conta, String senha, String campo) {
        try {
            conferir(conta.getUsername(), senha);
        } catch (BadCredentialsException e) {
            throw new CampoInvalidoException(HttpStatus.UNPROCESSABLE_CONTENT, campo, "A senha não confere.");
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
    static Authentication autenticar(Usuario usuario) {
        ContaLogada conta = new ContaLogada(usuario);
        conta.eraseCredentials();
        return UsernamePasswordAuthenticationToken.authenticated(conta, null, conta.getAuthorities());
    }
}

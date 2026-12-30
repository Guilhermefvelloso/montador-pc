package com.montadorpc.conta;

import java.util.Objects;

import com.montadorpc.conta.Codigos.Pedido;
import com.montadorpc.conta.Correspondencia.Navegador;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.web.server.ResponseStatusException;

/** O que quem já entrou muda na própria conta. O que ela não pode perder pede a senha outra vez. */
@Service
class ConfiguracoesService {

    private final ContaService contas;
    private final ContasNoBanco gravar;
    private final UsuarioRepository usuarios;
    private final PasswordEncoder senhas;
    private final ExameDaSenha exame;
    private final Codigos codigos;
    private final Correspondencia correspondencia;
    private final TransactionOperations transacao;

    ConfiguracoesService(ContaService contas, ContasNoBanco gravar, UsuarioRepository usuarios, PasswordEncoder senhas,
                         ExameDaSenha exame, Codigos codigos, Correspondencia correspondencia,
                         TransactionOperations transacao) {
        this.contas = contas;
        this.gravar = gravar;
        this.usuarios = usuarios;
        this.senhas = senhas;
        this.exame = exame;
        this.codigos = codigos;
        this.correspondencia = correspondencia;
        this.transacao = transacao;
    }

    void trocarNome(ContaLogada conta, String nome) {
        gravar.trocarNome(conta.getId(), nome);
    }

    /** O e-mail só muda depois do código que vai para o endereço novo. */
    Pedido pedirEmailNovo(ContaLogada conta, EmailNovoRequest novo, Navegador navegador) {
        correspondencia.exigir("Trocar o e-mail está indisponível no momento.");
        if (novo.email().equals(conta.getUsername())) {
            throw new CampoInvalidoException(HttpStatus.BAD_REQUEST, "email", "Este já é o e-mail da sua conta.");
        }
        contas.conferirDeNovo(conta, novo.senha(), "senha");
        Usuario usuario = usuarios.findById(conta.getId()).orElseThrow();
        return correspondencia.mandar(ParaQue.EMAIL, novo.email(), usuario.getNome(), null, usuario.getId(), navegador);
    }

    /** Devolve a pessoa já com o e-mail novo. O antigo fica sabendo. */
    Authentication confirmarEmailNovo(ContaLogada conta, String id, String codigo) {
        Pedido pedido = codigos.conferir(id, codigo, ParaQue.EMAIL);
        if (!Objects.equals(pedido.usuarioId(), conta.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Este código é de outra conta. Comece de novo.");
        }
        try {
            transacao.executeWithoutResult(t -> {
                codigos.gastar(pedido);
                gravar.trocarEmail(conta.getId(), pedido.email());
                codigos.esquecerDaConta(conta.getId());
            });
        } catch (DuplicateKeyException e) { // alguém criou uma conta com ele enquanto o código estava no caminho
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esse e-mail já é de outra conta.");
        }
        Usuario usuario = usuarios.findById(conta.getId()).orElseThrow();
        correspondencia.avisar(Cartas.emailTrocado(conta.getUsername(), usuario.getNome(), usuario.getEmail()));
        return ContaService.autenticar(usuario);
    }

    Authentication trocarSenha(ContaLogada conta, TrocaDeSenhaRequest troca) {
        contas.conferirDeNovo(conta, troca.atual(), "atual");
        Usuario usuario = usuarios.findById(conta.getId()).orElseThrow();
        if (troca.senha().equals(troca.atual())) {
            throw new CampoInvalidoException(HttpStatus.BAD_REQUEST, "senha", "Esta já é a sua senha. Escolha outra.");
        }
        exame.conferir(troca.senha(), usuario.getNome(), usuario.getEmail());
        String senhaHash = senhas.encode(troca.senha());
        transacao.executeWithoutResult(t -> {
            gravar.trocarSenha(usuario.getId(), senhaHash);
            codigos.esquecerDaConta(usuario.getId());
        });
        correspondencia.avisar(Cartas.senhaTrocada(usuario.getEmail(), usuario.getNome()));
        return ContaService.autenticar(usuario);
    }

    /** As montagens salvas vão junto, pelo ON DELETE CASCADE do banco. */
    void apagar(ContaLogada conta, ExclusaoRequest pedido) {
        contas.conferirDeNovo(conta, pedido.senha(), "senha");
        usuarios.deleteById(conta.getId());
    }
}

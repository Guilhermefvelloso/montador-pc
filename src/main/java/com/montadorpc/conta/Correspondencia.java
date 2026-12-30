package com.montadorpc.conta;

import java.util.Optional;

import com.montadorpc.conta.Codigos.Pedido;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** Junta o código, o limite de envios e o e-mail. Quem não pode receber um código recebe a explicação. */
@Component
class Correspondencia {

    private static final Logger LOG = LoggerFactory.getLogger(Correspondencia.class);

    private final UsuarioRepository usuarios;
    private final LimiteDeEnvios envios;
    private final Codigos codigos;
    private final Carteiro carteiro;

    Correspondencia(UsuarioRepository usuarios, LimiteDeEnvios envios, Codigos codigos, Carteiro carteiro) {
        this.usuarios = usuarios;
        this.envios = envios;
        this.codigos = codigos;
        this.carteiro = carteiro;
    }

    /** De onde veio o pedido e o código que este navegador já tinha pedido. */
    record Navegador(String endereco, String codigo) {
    }

    boolean disponivel() {
        return carteiro.disponivel();
    }

    void exigir(String recado) {
        if (!carteiro.disponivel()) {
            throw new SemCorreioException(recado);
        }
    }

    Pedido mandar(ParaQue para, String email, String nome, String senhaHash, Long usuarioId,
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

    /** O código novo invalida o anterior. */
    Pedido reenviar(Navegador navegador) {
        Pedido pedido = codigos.achar(navegador.codigo()).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Este navegador não tem um código em andamento. Comece de novo."));
        exigir("O envio de e-mails está indisponível no momento.");
        envios.contarCodigo(pedido.para(), pedido.email(), navegador.endereco());
        Optional<String> codigo = codigoPara(pedido);
        codigos.renovar(pedido, codigo);
        entregar(pedido, codigo);
        return codigos.achar(pedido.id()).orElseThrow();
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
    void avisar(Carta carta) {
        try {
            envios.contarAviso(carta.para());
            carteiro.entregar(carta);
        } catch (SemCorreioException | MuitasTentativasException e) {
            LOG.warn("Um aviso de segurança não saiu para {}", Codigos.mascarar(carta.para()));
        }
    }
}

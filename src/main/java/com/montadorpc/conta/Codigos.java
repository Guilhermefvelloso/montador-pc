package com.montadorpc.conta;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** Os códigos em andamento. O banco guarda só um resumo com chave secreta, nunca o código. */
@Component
class Codigos {

    static final Duration VALIDADE = Duration.ofMinutes(10);
    static final int ERROS = 5;
    /** Depois disso o pedido some, e com ele o nome e o e-mail de quem desistiu do cadastro. */
    static final Duration GUARDADO = Duration.ofHours(1);

    private static final Logger LOG = LoggerFactory.getLogger(Codigos.class);

    private final SecureRandom sorteio = new SecureRandom();
    private final JdbcClient banco;
    private final Clock relogio;
    private final String segredo;

    Codigos(JdbcClient banco, Clock relogio, @Value("${montador.codigo-segredo}") String segredo) {
        this.banco = banco;
        this.relogio = relogio;
        this.segredo = segredo;
    }

    String sortear() {
        return "%06d".formatted(sorteio.nextInt(1_000_000));
    }

    /** @param codigo vazio quando não existe código a acertar, e a tela não pode contar isso */
    Pedido guardar(ParaQue para, String email, String nome, String senhaHash, Long usuarioId, Optional<String> codigo) {
        apagarVencidos();
        String id = UUID.randomUUID().toString();
        banco.sql("""
                        insert into codigos (id, para, email, nome, senha_hash, usuario_id, resumo, erros, enviado_em)
                        values (:id, :para, :email, :nome, :senhaHash, :usuarioId, :resumo, 0, :agora)""")
                .param("id", id).param("para", para.name()).param("email", email).param("nome", nome)
                .param("senhaHash", senhaHash).param("usuarioId", usuarioId)
                .param("resumo", resumo(id, codigo)).param("agora", data(relogio.instant())).update();
        return achar(id).orElseThrow();
    }

    Optional<Pedido> achar(String id) {
        return id == null ? Optional.empty() : banco.sql("select * from codigos where id = :id and enviado_em > :limite")
                .param("id", id).param("limite", data(relogio.instant().minus(GUARDADO)))
                .query(Codigos::ler).optional();
    }

    /** Quem volta e corrige o nome ou a senha antes de poder pedir outro código continua com o que já recebeu. */
    void corrigir(Pedido pedido, String nome, String senhaHash) {
        banco.sql("update codigos set nome = :nome, senha_hash = :senhaHash where id = :id")
                .param("nome", nome).param("senhaHash", senhaHash).param("id", pedido.id()).update();
    }

    /** O código novo toma o lugar do anterior, que deixa de valer. */
    void renovar(Pedido pedido, Optional<String> codigo) {
        banco.sql("update codigos set resumo = :resumo, erros = 0, enviado_em = :agora where id = :id")
                .param("resumo", resumo(pedido.id(), codigo)).param("agora", data(relogio.instant()))
                .param("id", pedido.id()).update();
    }

    /**
     * Conta a tentativa antes de olhar o código: de vários pedidos ao mesmo tempo, só 5 chegam à comparação.
     * Acertar não gasta tentativa, porque a senha nova ainda pode ser recusada depois.
     */
    Pedido conferir(String id, String codigo, ParaQue... paras) {
        Pedido pedido = achar(id).filter(p -> List.of(paras).contains(p.para()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Este navegador não tem um código em andamento. Comece de novo."));
        int contou = banco.sql("""
                        update codigos set erros = erros + 1
                        where id = :id and erros < :maximo and enviado_em > :limite""")
                .param("id", id).param("maximo", ERROS)
                .param("limite", data(relogio.instant().minus(VALIDADE))).update();
        if (contou == 0) {
            throw naoValeMais("Esse código não vale mais. Peça outro.");
        }
        Pedido agora = achar(id).orElseThrow(() -> naoValeMais("Esse código já foi usado."));
        if (!iguais(agora.resumo(), resumo(id, Optional.of(codigo)))) {
            int restam = ERROS - agora.erros();
            LOG.info("Código errado para {} de {}; restam {}", pedido.para(), mascarar(pedido.email()), restam);
            if (restam <= 0) {
                throw naoValeMais("Foram %d códigos errados, e este parou de valer. Peça outro.".formatted(ERROS));
            }
            throw new CampoInvalidoException(HttpStatus.UNPROCESSABLE_CONTENT, "codigo",
                    "Código errado. Você ainda tem %d %s.".formatted(restam, restam == 1 ? "tentativa" : "tentativas"));
        }
        banco.sql("update codigos set erros = erros - 1 where id = :id and resumo = :resumo")
                .param("id", id).param("resumo", agora.resumo()).update();
        return agora;
    }

    /** Vale uma vez só: de dois pedidos com o código certo, o segundo não acha mais nada para apagar. */
    void gastar(Pedido pedido) {
        int gastou = banco.sql("delete from codigos where id = :id and resumo = :resumo")
                .param("id", pedido.id()).param("resumo", pedido.resumo()).update();
        if (gastou == 0) {
            throw naoValeMais("Esse código já foi usado.");
        }
    }

    void esquecer(String id) {
        if (id != null) {
            banco.sql("delete from codigos where id = :id").param("id", id).update();
        }
    }

    /** Senha ou e-mail trocado: o que estava em andamento para esta conta deixa de valer. */
    void esquecerDaConta(Long usuarioId) {
        banco.sql("delete from codigos where usuario_id = :id").param("id", usuarioId).update();
    }

    /** Na mesma hora em que o Spring Session limpa as sessões, para não acordar o banco duas vezes. */
    @Scheduled(cron = "${spring.session.jdbc.cleanup-cron}")
    void apagarVencidos() {
        banco.sql("delete from codigos where enviado_em <= :limite")
                .param("limite", data(relogio.instant().minus(GUARDADO))).update();
    }

    /** Segundos que faltam para poder pedir outro. */
    long reenviarEm(Pedido pedido) {
        Instant quando = pedido.enviadoEm().plus(LimiteDeEnvios.ESPERA);
        return Math.max(0, (Duration.between(relogio.instant(), quando).toMillis() + 999) / 1000);
    }

    boolean aindaVale(Pedido pedido) {
        return pedido.erros() < ERROS && pedido.enviadoEm().isAfter(relogio.instant().minus(VALIDADE));
    }

    /** "guilherme@gmail.com" vira "g***@gmail.com". */
    static String mascarar(String email) {
        int arroba = email.lastIndexOf('@');
        return email.substring(0, Math.min(1, arroba)) + "***" + email.substring(arroba);
    }

    /** O id entra na conta: o mesmo código em dois pedidos tem resumos diferentes. */
    private String resumo(String id, Optional<String> codigo) {
        // sem código, o resumo é o de um texto que ninguém consegue digitar
        String texto = id + " " + codigo.orElseGet(() -> UUID.randomUUID().toString());
        try {
            Mac hmac = Mac.getInstance("HmacSHA256");
            hmac.init(new SecretKeySpec(segredo.getBytes(UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(hmac.doFinal(texto.getBytes(UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e); // todo Java traz o HmacSHA256
        }
    }

    private static boolean iguais(String a, String b) {
        return MessageDigest.isEqual(a.getBytes(UTF_8), b.getBytes(UTF_8));
    }

    private static ResponseStatusException naoValeMais(String mensagem) {
        return new ResponseStatusException(HttpStatus.GONE, mensagem);
    }

    private static OffsetDateTime data(Instant instante) {
        return instante.atOffset(ZoneOffset.UTC);
    }

    private static Pedido ler(ResultSet linha, int numero) throws SQLException {
        return new Pedido(linha.getString("id"), ParaQue.valueOf(linha.getString("para")), linha.getString("email"),
                linha.getString("nome"), linha.getString("senha_hash"), linha.getObject("usuario_id", Long.class),
                linha.getString("resumo"), linha.getInt("erros"),
                linha.getObject("enviado_em", OffsetDateTime.class).toInstant());
    }

    record Pedido(String id, ParaQue para, String email, String nome, String senhaHash, Long usuarioId,
                  String resumo, int erros, Instant enviadoEm) {

        /** Sem o conteúdo, para nada disso ir parar em um registro por acidente. */
        @Override
        public String toString() {
            return "Pedido[" + para + "]";
        }
    }
}

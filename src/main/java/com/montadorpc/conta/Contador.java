package com.montadorpc.conta;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HexFormat;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionOperations;

/**
 * Conta tentativas no banco. O limite é um só para todas as cópias do site no ar
 * e continua valendo quando uma delas desliga.
 */
@Component
class Contador {

    private final JdbcClient banco;
    private final TransactionOperations transacao;
    private final Clock relogio;

    Contador(JdbcClient banco, TransactionOperations transacao, Clock relogio) {
        this.banco = banco;
        this.transacao = transacao;
        this.relogio = relogio;
    }

    /**
     * Soma mais uma vez. Depois do máximo, recusa até o prazo acabar, e insistir não aumenta a espera.
     *
     * @param renova se cada vez dentro do máximo recomeça o prazo
     */
    void contar(String oque, int maximo, Duration prazo, boolean renova) {
        String chave = resumo(oque);
        Instant agora = relogio.instant();
        banco.sql("delete from limites where ate <= :agora").param("agora", data(agora)).update();

        Contagem contagem;
        try {
            contagem = transacao.execute(t -> somar(chave, maximo, agora.plus(prazo), renova));
        } catch (DuplicateKeyException e) { // dois pedidos começaram a mesma conta ao mesmo tempo
            contagem = transacao.execute(t -> somar(chave, maximo, agora.plus(prazo), renova));
        }
        if (contagem.vezes() > maximo) {
            throw new MuitasTentativasException(Duration.between(agora, contagem.ate()));
        }
    }

    void zerar(String oque) {
        banco.sql("delete from limites where chave = :chave").param("chave", resumo(oque)).update();
    }

    /** O update segura a linha até o fim da transação: pedidos ao mesmo tempo contam um de cada vez. */
    private Contagem somar(String chave, int maximo, Instant ate, boolean renova) {
        int achou = banco.sql("""
                        update limites
                        set vezes = least(vezes, :maximo) + 1,
                            ate = case when vezes < :renovaAntesDe then :ate else ate end
                        where chave = :chave""")
                .param("maximo", maximo).param("renovaAntesDe", renova ? maximo : 0)
                .param("ate", data(ate)).param("chave", chave).update();
        if (achou == 0) {
            banco.sql("insert into limites (chave, vezes, ate) values (:chave, 1, :ate)")
                    .param("chave", chave).param("ate", data(ate)).update();
        }
        return banco.sql("select vezes, ate from limites where chave = :chave").param("chave", chave)
                .query((linha, i) -> new Contagem(linha.getInt("vezes"),
                        linha.getObject("ate", OffsetDateTime.class).toInstant()))
                .single();
    }

    private static OffsetDateTime data(Instant instante) {
        return instante.atOffset(ZoneOffset.UTC);
    }

    /** Nem o e-mail nem o endereço da pessoa ficam guardados, só este resumo. */
    private static String resumo(String texto) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(texto.getBytes(UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e); // todo Java traz o SHA-256
        }
    }

    private record Contagem(int vezes, Instant ate) {
    }
}

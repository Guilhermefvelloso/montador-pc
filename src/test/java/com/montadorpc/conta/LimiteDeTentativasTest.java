package com.montadorpc.conta;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.support.TransactionOperations;

/** O limite sozinho, com um relógio que o teste adianta. */
@SpringBootTest
@AutoConfigureMockMvc // o mesmo site dos outros testes, para não ligar mais um
class LimiteDeTentativasTest {

    private static final String EMAIL = "ana@teste.com";

    @Autowired
    private JdbcClient banco;

    private final Relogio relogio = new Relogio();
    private LimiteDeTentativas limite;

    @BeforeEach
    void comecarDoZero(@Autowired TransactionOperations transacao) {
        banco.sql("delete from limites").update();
        limite = new LimiteDeTentativas(new Contador(banco, transacao, relogio));
    }

    @Test
    void travaNaSextaEDestravaDepoisDaEspera() {
        contar(LimiteDeTentativas.MAXIMO);
        assertTravado();

        relogio.adiantar(LimiteDeTentativas.ESPERA.minusSeconds(1));
        assertTravado();

        relogio.adiantar(Duration.ofSeconds(1));
        assertThatCode(() -> limite.contar(EMAIL)).doesNotThrowAnyException();
    }

    @Test
    void cadaSenhaErradaRecomecaAEspera() {
        for (int i = 0; i < LimiteDeTentativas.MAXIMO; i++) {
            relogio.adiantar(LimiteDeTentativas.ESPERA.minusSeconds(1));
            limite.contar(EMAIL);
        }
        assertTravado();
    }

    @Test
    void insistirTravadoNaoAumentaAEspera() {
        contar(LimiteDeTentativas.MAXIMO);
        for (int i = 0; i < 9; i++) {
            relogio.adiantar(Duration.ofMinutes(1));
            assertTravado();
        }
        relogio.adiantar(Duration.ofMinutes(1));
        assertThatCode(() -> limite.contar(EMAIL)).doesNotThrowAnyException();
    }

    @Test
    void acertarZera() {
        contar(LimiteDeTentativas.MAXIMO);
        limite.zerar(EMAIL);
        assertThatCode(() -> contar(LimiteDeTentativas.MAXIMO)).doesNotThrowAnyException();
    }

    @Test
    void pedidosAoMesmoTempoNaoFuramOLimite() throws Exception {
        try (ExecutorService robos = Executors.newFixedThreadPool(12)) {
            List<Callable<Boolean>> pedidos = new ArrayList<>();
            for (int i = 0; i < 40; i++) {
                pedidos.add(() -> {
                    try {
                        limite.contar(EMAIL);
                        return true;
                    } catch (MuitasTentativasException e) {
                        return false;
                    }
                });
            }
            int passaram = 0;
            for (Future<Boolean> resposta : robos.invokeAll(pedidos)) {
                passaram += resposta.get() ? 1 : 0;
            }
            assertThat(passaram).isEqualTo(LimiteDeTentativas.MAXIMO);
        }
    }

    @Test
    void oBancoNaoGuardaOEmailEAsContagensVencidasSaem() {
        contar(1);
        assertThat(chaves()).singleElement().asString().matches("[0-9a-f]{64}");

        relogio.adiantar(LimiteDeTentativas.ESPERA);
        limite.contar("bia@teste.com");
        assertThat(chaves()).hasSize(1); // só a da Bia
    }

    private List<String> chaves() {
        return banco.sql("select chave from limites").query(String.class).list();
    }

    private void contar(int vezes) {
        for (int i = 0; i < vezes; i++) {
            limite.contar(EMAIL);
        }
    }

    private void assertTravado() {
        assertThatThrownBy(() -> limite.contar(EMAIL)).isInstanceOf(MuitasTentativasException.class);
    }

    private static class Relogio extends Clock {

        private Instant agora = Instant.parse("2026-01-01T12:00:00Z");

        void adiantar(Duration tempo) {
            agora = agora.plus(tempo);
        }

        @Override
        public Instant instant() {
            return agora;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zona) {
            return this;
        }
    }
}

package com.montadorpc.conta;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

/** O limite sozinho, com um relógio que o teste adianta. */
class LimiteDeTentativasTest {

    private static final String EMAIL = "ana@teste.com";

    private final Relogio relogio = new Relogio();
    private final LimiteDeTentativas limite = new LimiteDeTentativas(relogio);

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
    void muitosEmailsInventadosNaoDestravamQuemEstaTravado() {
        contar(LimiteDeTentativas.MAXIMO);
        assertTravado();
        for (int i = 0; i < LimiteDeTentativas.MAXIMO_DE_EMAILS + 50; i++) {
            limite.contar("robo" + i + "@teste.com");
        }
        assertTravado();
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

package com.montadorpc.conta;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/**
 * Trava um e-mail por alguns minutos depois de várias senhas erradas seguidas.
 * Vale também para e-mail sem conta, para a trava não revelar quem tem cadastro.
 */
@Component
class LimiteDeTentativas {

    static final int MAXIMO = 5;
    static final Duration ESPERA = Duration.ofMinutes(10);

    /** Teto de memória, para ninguém encher o servidor com e-mails inventados. */
    static final int MAXIMO_DE_EMAILS = 10_000;

    private final Map<String, Registro> registros = new ConcurrentHashMap<>();
    private final Clock relogio;

    LimiteDeTentativas(Clock relogio) {
        this.relogio = relogio;
    }

    /**
     * Conta a tentativa antes de a senha ser conferida, para vários pedidos ao
     * mesmo tempo não furarem o limite. Se der certo, {@link #zerar} desfaz.
     */
    void contar(String email) {
        Instant agora = relogio.instant();
        if (registros.size() >= MAXIMO_DE_EMAILS) {
            limpar(agora);
        }
        Registro registro = registros.compute(email, (chave, atual) -> {
            if (atual == null || !agora.isBefore(atual.ate())) {
                return new Registro(1, agora.plus(ESPERA));
            }
            if (atual.vezes() < MAXIMO) {
                return new Registro(atual.vezes() + 1, agora.plus(ESPERA));
            }
            return new Registro(MAXIMO + 1, atual.ate()); // travado: insistir não aumenta a espera
        });
        if (registro.vezes() > MAXIMO) {
            throw new MuitasTentativasException(Duration.between(agora, registro.ate()));
        }
    }

    void zerar(String email) {
        registros.remove(email);
    }

    private void limpar(Instant agora) {
        registros.values().removeIf(r -> !agora.isBefore(r.ate()));
        if (registros.size() >= MAXIMO_DE_EMAILS) {
            registros.values().removeIf(r -> r.vezes() <= MAXIMO);
        }
    }

    private record Registro(int vezes, Instant ate) {
    }
}

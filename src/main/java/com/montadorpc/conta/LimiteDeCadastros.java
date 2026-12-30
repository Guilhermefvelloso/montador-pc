package com.montadorpc.conta;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/** Impede que o mesmo endereço de internet crie contas em massa. */
@Component
class LimiteDeCadastros {

    /** Folga para várias pessoas na mesma rede, como em uma faculdade. */
    static final int MAXIMO = 10;
    static final Duration PERIODO = Duration.ofHours(1);

    /** Teto de memória. Passando dele, os registros vencidos saem. */
    static final int MAXIMO_DE_ENDERECOS = 10_000;

    private final Map<String, Registro> registros = new ConcurrentHashMap<>();
    private final Clock relogio;

    LimiteDeCadastros(Clock relogio) {
        this.relogio = relogio;
    }

    void contar(String endereco) {
        Instant agora = relogio.instant();
        if (registros.size() >= MAXIMO_DE_ENDERECOS) {
            registros.values().removeIf(r -> !agora.isBefore(r.ate()));
        }
        Registro registro = registros.compute(endereco, (chave, atual) ->
                atual == null || !agora.isBefore(atual.ate())
                        ? new Registro(1, agora.plus(PERIODO))
                        : new Registro(Math.min(atual.vezes(), MAXIMO) + 1, atual.ate()));
        if (registro.vezes() > MAXIMO) {
            throw new MuitasTentativasException(Duration.between(agora, registro.ate()));
        }
    }

    private record Registro(int vezes, Instant ate) {
    }
}

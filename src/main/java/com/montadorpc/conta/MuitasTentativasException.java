package com.montadorpc.conta;

import java.time.Duration;

public class MuitasTentativasException extends RuntimeException {

    private final Duration espera;

    MuitasTentativasException(Duration espera) {
        super("Muitas tentativas seguidas");
        this.espera = espera;
    }

    public Duration getEspera() {
        return espera;
    }
}

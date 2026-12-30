package com.montadorpc.conta;

/** O formato do código, conferido antes de gastar uma tentativa. */
final class CodigoValido {

    static final String FORMATO = "[0-9]{6}";
    static final String MENSAGEM = "Digite os 6 números do código.";

    private CodigoValido() {
    }
}

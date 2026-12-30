package com.montadorpc.conta;

/** O e-mail não pode sair agora. A mensagem é a que a pessoa lê. */
public class SemCorreioException extends RuntimeException {

    SemCorreioException(String mensagem) {
        super(mensagem);
    }
}

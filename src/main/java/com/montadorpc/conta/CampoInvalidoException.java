package com.montadorpc.conta;

import org.springframework.http.HttpStatus;

/** Um campo que só dá para conferir depois da validação comum. A tela mostra o erro embaixo dele. */
public class CampoInvalidoException extends RuntimeException {

    private final HttpStatus status;
    private final String campo;

    CampoInvalidoException(HttpStatus status, String campo, String mensagem) {
        super(mensagem);
        this.status = status;
        this.campo = campo;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getCampo() {
        return campo;
    }
}

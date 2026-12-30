package com.montadorpc.conta;

public record RecuperacaoRequest(@EmailValido String email) {

    public RecuperacaoRequest {
        email = ContaService.normalizar(email);
    }
}

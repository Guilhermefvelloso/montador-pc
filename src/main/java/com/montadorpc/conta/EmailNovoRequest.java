package com.montadorpc.conta;

import jakarta.validation.constraints.NotBlank;

public record EmailNovoRequest(@EmailValido String email,
                               @NotBlank(message = "Informe a sua senha atual.") String senha) {

    public EmailNovoRequest {
        email = ContaService.normalizar(email);
    }
}

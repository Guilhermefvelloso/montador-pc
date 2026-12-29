package com.montadorpc.conta;

import jakarta.validation.constraints.NotBlank;

public record EntradaRequest(
        @NotBlank(message = "Informe o seu e-mail.") String email,
        @NotBlank(message = "Informe a sua senha.") String senha) {
}

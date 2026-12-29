package com.montadorpc.conta;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CadastroRequest(
        @NotBlank(message = "Informe o seu nome.")
        @Size(max = 80, message = "O nome pode ter até 80 letras.")
        String nome,

        @NotBlank(message = "Informe o seu e-mail.")
        @Email(regexp = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+", message = "Informe um e-mail válido, como nome@exemplo.com.")
        @Size(max = 254, message = "Esse e-mail é longo demais.")
        String email,

        @SenhaValida
        String senha) {

    public CadastroRequest {
        nome = nome == null ? null : nome.strip();
        email = ContaService.normalizar(email);
    }
}

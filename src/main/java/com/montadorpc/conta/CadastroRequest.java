package com.montadorpc.conta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CadastroRequest(
        @NotBlank(message = "Informe o seu nome.")
        @Size(max = 80, message = "O nome pode ter até 80 letras.")
        String nome,
        @EmailValido String email,
        @SenhaValida String senha) {

    public CadastroRequest {
        nome = arrumar(nome);
        email = ContaService.normalizar(email);
    }

    static String arrumar(String nome) {
        return nome == null ? null : nome.strip().replaceAll("\\s+", " ");
    }
}

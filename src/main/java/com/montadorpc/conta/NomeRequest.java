package com.montadorpc.conta;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NomeRequest(@NotBlank(message = "Informe o seu nome.")
                          @Size(max = 80, message = "O nome pode ter até 80 letras.")
                          String nome) {

    public NomeRequest {
        nome = CadastroRequest.arrumar(nome);
    }
}

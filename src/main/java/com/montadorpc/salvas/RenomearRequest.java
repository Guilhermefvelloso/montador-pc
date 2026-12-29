package com.montadorpc.salvas;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RenomearRequest(
        @NotBlank(message = "Dê um nome para a montagem.")
        @Size(max = 80, message = "O nome pode ter até 80 letras.")
        String nome) {

    public RenomearRequest {
        nome = nome == null ? null : nome.strip();
    }
}

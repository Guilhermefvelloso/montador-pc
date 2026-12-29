package com.montadorpc.salvas;

import com.montadorpc.montagem.Selecao;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SalvarRequest(
        @NotBlank(message = "Dê um nome para a montagem.")
        @Size(max = 80, message = "O nome pode ter até 80 letras.")
        String nome,

        @Valid
        @NotNull(message = "Escolha pelo menos uma peça antes de salvar.")
        Selecao pecas) {

    public SalvarRequest {
        nome = nome == null ? null : nome.strip();
    }
}

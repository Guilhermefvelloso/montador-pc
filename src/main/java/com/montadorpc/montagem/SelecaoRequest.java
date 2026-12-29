package com.montadorpc.montagem;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** Códigos das peças escolhidas; o que não veio ainda não foi escolhido. */
public record SelecaoRequest(
        String processador,
        String placaMae,
        String memoria,
        @Min(value = 1, message = "Escolha pelo menos 1 kit de memória.")
        @Max(value = 4, message = "Escolha no máximo 4 kits de memória.")
        Integer kits,
        String placaDeVideo,
        String armazenamento,
        String fonte,
        String gabinete,
        String ventoinha) {
}

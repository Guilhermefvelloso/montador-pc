package com.montadorpc.sugestao;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

public record SugestaoRequest(
        @NotNull(message = "Diga quanto você quer gastar.")
        @DecimalMin(value = "1", message = "O orçamento precisa ser de pelo menos R$ 1.")
        @DecimalMax(value = "100000", message = "O orçamento pode ir até R$ 100.000.")
        @Digits(integer = 6, fraction = 2, message = "Escreva o orçamento em reais, como 5000 ou 5000.50.")
        BigDecimal orcamento,

        @NotNull(message = "Escolha para que você vai usar o PC.")
        Uso uso) {
}

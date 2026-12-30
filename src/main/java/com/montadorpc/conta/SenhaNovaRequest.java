package com.montadorpc.conta;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** O código e a senha nova chegam juntos: não existe um meio-termo em que o código já passou e a senha não. */
public record SenhaNovaRequest(@NotNull(message = CodigoValido.MENSAGEM)
                               @Pattern(regexp = CodigoValido.FORMATO, message = CodigoValido.MENSAGEM)
                               String codigo,
                               @SenhaValida String senha) {
}

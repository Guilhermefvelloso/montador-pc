package com.montadorpc.conta;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record ConfirmacaoRequest(@NotNull(message = CodigoValido.MENSAGEM)
                                 @Pattern(regexp = CodigoValido.FORMATO, message = CodigoValido.MENSAGEM)
                                 String codigo) {
}

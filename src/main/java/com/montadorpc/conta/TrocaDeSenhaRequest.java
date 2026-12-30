package com.montadorpc.conta;

import jakarta.validation.constraints.NotBlank;

public record TrocaDeSenhaRequest(@NotBlank(message = "Informe a sua senha atual.") String atual,
                                  @SenhaValida String senha) {
}

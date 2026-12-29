package com.montadorpc.conta;

import jakarta.validation.constraints.NotBlank;

/** A senha confirma que é a própria pessoa apagando a conta. */
public record ExclusaoRequest(@NotBlank(message = "Informe a sua senha para confirmar.") String senha) {
}

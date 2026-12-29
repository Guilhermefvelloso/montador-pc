package com.montadorpc.conta;

public record ContaResponse(String nome, String email) {

    static ContaResponse de(ContaLogada conta) {
        return new ContaResponse(conta.getNome(), conta.getUsername());
    }
}

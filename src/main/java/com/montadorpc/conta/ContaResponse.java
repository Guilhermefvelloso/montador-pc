package com.montadorpc.conta;

public record ContaResponse(String nome, String email) {

    static ContaResponse de(Usuario usuario) {
        return new ContaResponse(usuario.getNome(), usuario.getEmail());
    }
}

package com.montadorpc.conta;

import java.util.List;

import org.springframework.security.core.userdetails.User;

/** A conta guardada na sessão. O Spring apaga o hash da senha daqui assim que o login termina. */
public class ContaLogada extends User {

    /** Fixo, para mudar esta classe não derrubar quem já está logado. */
    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String nome;

    ContaLogada(Usuario usuario) {
        super(usuario.getEmail(), usuario.getSenhaHash(), List.of());
        this.id = usuario.getId();
        this.nome = usuario.getNome();
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }
}

package com.montadorpc.conta;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Quem tem conta no site. Quem grava é o {@link ContasNoBanco}. */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nome;

    /** Sempre em minúsculas. */
    @Column(nullable = false, unique = true, length = 254)
    private String email;

    /** A senha nunca é guardada, só o resultado do BCrypt. */
    @Column(nullable = false, length = 100)
    private String senhaHash;

    @Column(nullable = false, updatable = false)
    private Instant criadoEm;

    /** Vazio nas contas de antes dos códigos, até o próximo login. */
    private Instant emailConfirmadoEm;

    /** Exigido pela JPA. */
    protected Usuario() {
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public boolean isEmailConfirmado() {
        return emailConfirmadoEm != null;
    }
}

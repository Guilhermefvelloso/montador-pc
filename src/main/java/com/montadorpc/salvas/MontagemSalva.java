package com.montadorpc.salvas;

import java.time.Instant;

import com.montadorpc.montagem.Selecao;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Uma montagem guardada na conta de alguém. */
@Entity
@Table(name = "montagens_salvas")
public class MontagemSalva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** De quem é: só essa pessoa enxerga a montagem. */
    @Column(nullable = false, updatable = false)
    private Long usuarioId;

    @Column(nullable = false, length = 80)
    private String nome;

    /** Só os códigos: os dados e o preço vêm do catálogo na hora de abrir. */
    @Embedded
    private Selecao pecas;

    @Column(nullable = false, updatable = false)
    private Instant criadaEm;

    @Column(nullable = false)
    private Instant atualizadaEm;

    /** Exigido pela JPA. */
    protected MontagemSalva() {
    }

    MontagemSalva(Long usuarioId, String nome, Selecao pecas) {
        this.usuarioId = usuarioId;
        this.criadaEm = Instant.now();
        salvarPorCima(nome, pecas);
    }

    void salvarPorCima(String nome, Selecao pecas) {
        this.pecas = pecas;
        renomear(nome);
    }

    void renomear(String nome) {
        this.nome = nome;
        this.atualizadaEm = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Selecao getPecas() {
        return pecas;
    }

    public Instant getAtualizadaEm() {
        return atualizadaEm;
    }
}

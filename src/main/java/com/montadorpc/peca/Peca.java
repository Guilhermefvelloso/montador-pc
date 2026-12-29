package com.montadorpc.peca;

import java.math.BigDecimal;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

/**
 * O que toda peça tem em comum. Cada tipo guarda os próprios dados técnicos
 * na subclasse; no banco, todas ficam na tabela "pecas".
 */
@Entity
@Table(name = "pecas")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo", length = 20)
public abstract class Peca {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Identificador legível, usado na API e no link da montagem. */
    @Column(nullable = false, unique = true, length = 60)
    private String codigo;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 40)
    private String marca;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    /** Exigido pela JPA. */
    protected Peca() {
    }

    protected Peca(String codigo, String nome, String marca, BigDecimal preco) {
        this.codigo = codigo;
        this.nome = nome;
        this.marca = marca;
        this.preco = preco;
    }

    public abstract TipoPeca getTipo();

    public abstract List<Especificacao> especificacoes();

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public String getMarca() {
        return marca;
    }

    public BigDecimal getPreco() {
        return preco;
    }
}

package com.montadorpc.peca;

import java.math.BigDecimal;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Ventoinhas de gabinete: um pacote com uma ou mais. */
@Entity
@DiscriminatorValue("VENTOINHA")
public class Ventoinha extends Peca {

    /** Quantas vêm no pacote. A coluna é a mesma do gabinete. */
    @Column(name = "ventoinhas")
    private Integer quantidade;

    @Column(name = "tamanho_mm")
    private Integer tamanhoMm;

    private Boolean rgb;

    protected Ventoinha() {
    }

    public Ventoinha(String codigo, String nome, String marca, BigDecimal preco, int quantidade,
                     int tamanhoMm, boolean rgb) {
        super(codigo, nome, marca, preco);
        this.quantidade = quantidade;
        this.tamanhoMm = tamanhoMm;
        this.rgb = rgb;
    }

    @Override
    public TipoPeca getTipo() {
        return TipoPeca.VENTOINHA;
    }

    @Override
    public List<Especificacao> especificacoes() {
        return List.of(
                new Especificacao("Quantidade", quantidade == 1 ? "1 ventoinha" : quantidade + " ventoinhas"),
                new Especificacao("Tamanho", tamanhoMm + " mm"),
                new Especificacao("Iluminação", rgb ? "RGB" : "Sem luz"));
    }

    public int getQuantidade() {
        return quantidade;
    }
}

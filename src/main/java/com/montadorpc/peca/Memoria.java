package com.montadorpc.peca;

import java.math.BigDecimal;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/** Um kit de memória: pode vir com um ou mais pentes. */
@Entity
@DiscriminatorValue("MEMORIA")
public class Memoria extends Peca {

    private String tipoMemoria;
    private Integer pentes;

    @Column(name = "gb_por_pente")
    private Integer gbPorPente;

    private Integer velocidadeMts;

    protected Memoria() {
    }

    public Memoria(String codigo, String nome, String marca, BigDecimal preco, String tipoMemoria,
                   int pentes, int gbPorPente, int velocidadeMts) {
        super(codigo, nome, marca, preco);
        this.tipoMemoria = tipoMemoria;
        this.pentes = pentes;
        this.gbPorPente = gbPorPente;
        this.velocidadeMts = velocidadeMts;
    }

    public int capacidadeGb() {
        return pentes * gbPorPente;
    }

    @Override
    public TipoPeca getTipo() {
        return TipoPeca.MEMORIA;
    }

    @Override
    public List<Especificacao> especificacoes() {
        return List.of(
                new Especificacao("Tipo", tipoMemoria),
                new Especificacao("Kit", pentes + " x " + gbPorPente + " GB"),
                new Especificacao("Velocidade", velocidadeMts + " MT/s"));
    }

    public String getTipoMemoria() {
        return tipoMemoria;
    }

    public int getPentes() {
        return pentes;
    }
}

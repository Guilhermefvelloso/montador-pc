package com.montadorpc.peca;

import java.math.BigDecimal;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("PLACA_MAE")
public class PlacaMae extends Peca {

    private String soquete;
    private String chipset;
    private String tipoMemoria;
    private Integer slotsMemoria;

    @Column(name = "memoria_maxima_gb")
    private Integer memoriaMaximaGb;

    /** Tamanho da placa: "ATX" ou "Micro-ATX". */
    private String formato;

    /** Geração PCIe do slot M.2 mais rápido. */
    @Column(name = "m2_geracao")
    private Integer m2Geracao;

    protected PlacaMae() {
    }

    public PlacaMae(String codigo, String nome, String marca, BigDecimal preco, String soquete,
                    String chipset, String tipoMemoria, int slotsMemoria, int memoriaMaximaGb,
                    String formato, int m2Geracao) {
        super(codigo, nome, marca, preco);
        this.soquete = soquete;
        this.chipset = chipset;
        this.tipoMemoria = tipoMemoria;
        this.slotsMemoria = slotsMemoria;
        this.memoriaMaximaGb = memoriaMaximaGb;
        this.formato = formato;
        this.m2Geracao = m2Geracao;
    }

    @Override
    public TipoPeca getTipo() {
        return TipoPeca.PLACA_MAE;
    }

    @Override
    public List<Especificacao> especificacoes() {
        return List.of(
                new Especificacao("Soquete", soquete),
                new Especificacao("Chipset", chipset),
                new Especificacao("Memória", tipoMemoria + ", " + slotsMemoria + " slots"),
                new Especificacao("Máximo", memoriaMaximaGb + " GB"),
                new Especificacao("Tamanho", formato),
                new Especificacao("M.2", "PCIe " + m2Geracao + ".0"));
    }

    public String getSoquete() {
        return soquete;
    }

    public String getChipset() {
        return chipset;
    }

    public String getTipoMemoria() {
        return tipoMemoria;
    }

    public int getSlotsMemoria() {
        return slotsMemoria;
    }

    public String getFormato() {
        return formato;
    }

    public int getM2Geracao() {
        return m2Geracao;
    }

    public int getMemoriaMaximaGb() {
        return memoriaMaximaGb;
    }
}

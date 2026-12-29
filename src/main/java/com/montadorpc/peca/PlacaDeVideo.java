package com.montadorpc.peca;

import java.math.BigDecimal;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("PLACA_DE_VIDEO")
public class PlacaDeVideo extends Peca {

    @Column(name = "vram_gb")
    private Integer vramGb;

    private Integer consumoWatts;

    /** Comprimento típico; varia conforme a marca que fabrica. */
    private Integer comprimentoMm;

    protected PlacaDeVideo() {
    }

    public PlacaDeVideo(String codigo, String nome, String marca, BigDecimal preco, int vramGb,
                        int consumoWatts, int comprimentoMm) {
        super(codigo, nome, marca, preco);
        this.vramGb = vramGb;
        this.consumoWatts = consumoWatts;
        this.comprimentoMm = comprimentoMm;
    }

    @Override
    public TipoPeca getTipo() {
        return TipoPeca.PLACA_DE_VIDEO;
    }

    @Override
    public List<Especificacao> especificacoes() {
        return List.of(
                new Especificacao("Memória", vramGb + " GB"),
                new Especificacao("Consumo", consumoWatts + " W"),
                new Especificacao("Comprimento", comprimentoMm + " mm"));
    }

    public int getComprimentoMm() {
        return comprimentoMm;
    }

    public int getConsumoWatts() {
        return consumoWatts;
    }
}

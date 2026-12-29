package com.montadorpc.peca;

import java.math.BigDecimal;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("PLACA_DE_VIDEO")
public class PlacaDeVideo extends Peca implements ComPassmark {

    @Column(name = "vram_gb")
    private Integer vramGb;

    private Integer consumoWatts;

    /** Comprimento típico; varia conforme a marca que fabrica. */
    private Integer comprimentoMm;

    /** A fonte mínima que a NVIDIA ou a AMD pede para um PC com esta placa. */
    private Integer fonteMinimaWatts;

    private Integer passmark;

    protected PlacaDeVideo() {
    }

    public PlacaDeVideo(String codigo, String nome, String marca, BigDecimal preco, int vramGb,
                        int consumoWatts, int comprimentoMm, int fonteMinimaWatts, int passmark) {
        super(codigo, nome, marca, preco);
        this.vramGb = vramGb;
        this.consumoWatts = consumoWatts;
        this.comprimentoMm = comprimentoMm;
        this.fonteMinimaWatts = fonteMinimaWatts;
        this.passmark = passmark;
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
                new Especificacao("Comprimento", comprimentoMm + " mm"),
                new Especificacao("Fonte mínima", fonteMinimaWatts + " W"));
    }

    public int getVramGb() {
        return vramGb;
    }

    public int getComprimentoMm() {
        return comprimentoMm;
    }

    public int getConsumoWatts() {
        return consumoWatts;
    }

    public int getFonteMinimaWatts() {
        return fonteMinimaWatts;
    }

    @Override
    public int getPassmark() {
        return passmark;
    }
}

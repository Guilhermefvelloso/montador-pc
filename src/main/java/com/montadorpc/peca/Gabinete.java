package com.montadorpc.peca;

import java.math.BigDecimal;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("GABINETE")
public class Gabinete extends Peca {

    /** Tamanhos de placa-mãe que cabem, separados por vírgula. */
    private String formatosAceitos;

    @Column(name = "video_maximo_mm")
    private Integer videoMaximoMm;

    private Integer ventoinhas;

    protected Gabinete() {
    }

    public Gabinete(String codigo, String nome, String marca, BigDecimal preco, String formatosAceitos,
                    int videoMaximoMm, int ventoinhas) {
        super(codigo, nome, marca, preco);
        this.formatosAceitos = formatosAceitos;
        this.videoMaximoMm = videoMaximoMm;
        this.ventoinhas = ventoinhas;
    }

    public boolean aceita(String formato) {
        return List.of(formatosAceitos.split(",")).contains(formato);
    }

    @Override
    public TipoPeca getTipo() {
        return TipoPeca.GABINETE;
    }

    @Override
    public List<Especificacao> especificacoes() {
        return List.of(
                new Especificacao("Placa-mãe até", formatosAceitos.split(",")[0]),
                new Especificacao("Vídeo até", videoMaximoMm + " mm"),
                new Especificacao("Ventoinhas", ventoinhas.toString()));
    }

    /** Quantas já vêm no gabinete. */
    public int getVentoinhas() {
        return ventoinhas;
    }

    public int getVideoMaximoMm() {
        return videoMaximoMm;
    }
}

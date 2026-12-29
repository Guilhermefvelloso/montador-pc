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
    private Integer ventoinhasMaximo;

    protected Gabinete() {
    }

    public Gabinete(String codigo, String nome, String marca, BigDecimal preco, String formatosAceitos,
                    int videoMaximoMm, int ventoinhas, int ventoinhasMaximo) {
        super(codigo, nome, marca, preco);
        this.formatosAceitos = formatosAceitos;
        this.videoMaximoMm = videoMaximoMm;
        this.ventoinhas = ventoinhas;
        this.ventoinhasMaximo = ventoinhasMaximo;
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
                new Especificacao("Ventoinhas", ventoinhas + " em " + ventoinhasMaximo + " lugares"));
    }

    /** Quantas já vêm no gabinete. */
    public int getVentoinhas() {
        return ventoinhas;
    }

    /** Quantas cabem ao todo, contando as que já vêm. */
    public int getVentoinhasMaximo() {
        return ventoinhasMaximo;
    }

    public int getVideoMaximoMm() {
        return videoMaximoMm;
    }
}

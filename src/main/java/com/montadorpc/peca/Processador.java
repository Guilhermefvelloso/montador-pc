package com.montadorpc.peca;

import java.math.BigDecimal;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("PROCESSADOR")
public class Processador extends Peca implements ComPassmark {

    private String soquete;
    private Integer nucleos;
    private Integer threads;
    private Boolean videoIntegrado;

    /** Consumo máximo em carga, não o TDP de base. */
    private Integer consumoWatts;

    /** Chipsets que podem precisar de atualização de BIOS, separados por vírgula. */
    @Column(name = "chipsets_bios")
    private String chipsetsBios;

    private Integer passmark;

    protected Processador() {
    }

    public Processador(String codigo, String nome, String marca, BigDecimal preco, String soquete,
                       int nucleos, int threads, boolean videoIntegrado, int consumoWatts,
                       String chipsetsBios, int passmark) {
        super(codigo, nome, marca, preco);
        this.soquete = soquete;
        this.nucleos = nucleos;
        this.threads = threads;
        this.videoIntegrado = videoIntegrado;
        this.consumoWatts = consumoWatts;
        this.chipsetsBios = chipsetsBios;
        this.passmark = passmark;
    }

    public boolean podePrecisarDeBios(String chipset) {
        return chipsetsBios != null && List.of(chipsetsBios.split(",")).contains(chipset);
    }

    @Override
    public TipoPeca getTipo() {
        return TipoPeca.PROCESSADOR;
    }

    @Override
    public List<Especificacao> especificacoes() {
        return List.of(
                new Especificacao("Soquete", soquete),
                new Especificacao("Núcleos", nucleos + " / " + threads + " threads"),
                new Especificacao("Vídeo integrado", videoIntegrado ? "Sim" : "Não"),
                new Especificacao("Consumo", consumoWatts + " W"));
    }

    public String getSoquete() {
        return soquete;
    }

    public boolean temVideoIntegrado() {
        return videoIntegrado;
    }

    public int getConsumoWatts() {
        return consumoWatts;
    }

    @Override
    public int getPassmark() {
        return passmark;
    }
}

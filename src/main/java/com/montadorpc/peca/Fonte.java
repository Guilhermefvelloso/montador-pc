package com.montadorpc.peca;

import java.math.BigDecimal;
import java.util.List;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("FONTE")
public class Fonte extends Peca {

    /** Os selos 80 Plus que desperdiçam menos energia. */
    private static final List<String> SELOS_ECONOMICOS =
            List.of("80 Plus Gold", "80 Plus Platinum", "80 Plus Titanium");

    private Integer potenciaWatts;
    private String certificacao;

    protected Fonte() {
    }

    public Fonte(String codigo, String nome, String marca, BigDecimal preco, int potenciaWatts,
                 String certificacao) {
        super(codigo, nome, marca, preco);
        this.potenciaWatts = potenciaWatts;
        this.certificacao = certificacao;
    }

    @Override
    public TipoPeca getTipo() {
        return TipoPeca.FONTE;
    }

    @Override
    public List<Especificacao> especificacoes() {
        return List.of(
                new Especificacao("Potência", potenciaWatts + " W"),
                new Especificacao("Selo", certificacao));
    }

    public boolean ehEconomica() {
        return SELOS_ECONOMICOS.contains(certificacao);
    }

    public int getPotenciaWatts() {
        return potenciaWatts;
    }
}

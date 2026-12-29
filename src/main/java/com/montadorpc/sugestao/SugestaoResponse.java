package com.montadorpc.sugestao;

import java.math.BigDecimal;

import com.montadorpc.montagem.MontagemResponse;

/**
 * A montagem sugerida e o porquê dela. Quando o dinheiro não dá, montagem, sobra e motivo vêm
 * nulos, e valorMinimo diz a partir de quanto existe um PC completo para esse uso.
 */
public record SugestaoResponse(
        Uso uso,
        BigDecimal orcamento,
        BigDecimal valorMinimo,
        MontagemResponse montagem,
        BigDecimal sobra,
        String motivo,
        /** Verdadeiro quando nem com mais dinheiro a sugestão mudaria. */
        boolean noMaximo) {

    static SugestaoResponse semDinheiro(Uso uso, BigDecimal orcamento, BigDecimal valorMinimo) {
        return new SugestaoResponse(uso, orcamento, valorMinimo, null, null, null, false);
    }
}

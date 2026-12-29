package com.montadorpc.montagem;

import java.math.BigDecimal;
import java.util.List;

import com.montadorpc.peca.PecaResponse;
import com.montadorpc.peca.TipoPeca;

public record MontagemResponse(
        Situacao situacao,
        boolean completa,
        List<TipoPeca> faltando,
        List<PecaResponse> pecas,
        int kitsDeMemoria,
        BigDecimal total,
        int consumoWatts,
        int fonteRecomendadaWatts,
        List<Problema> problemas) {

    static MontagemResponse de(Montagem m, List<Problema> problemas) {
        List<TipoPeca> faltando = m.faltando();
        return new MontagemResponse(Situacao.de(problemas), faltando.isEmpty(), faltando,
                m.pecas().map(PecaResponse::de).toList(), m.kitsDeMemoria(), m.total(),
                m.consumoWatts(), m.fonteRecomendadaWatts(), problemas);
    }
}

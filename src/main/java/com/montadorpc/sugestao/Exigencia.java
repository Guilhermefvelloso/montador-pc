package com.montadorpc.sugestao;

import java.util.function.ToIntFunction;

import com.montadorpc.montagem.Montagem;
import com.montadorpc.peca.TipoPeca;

/** O que dá para exigir de uma montagem, sempre como "pelo menos tanto". */
enum Exigencia {

    MEMORIA_GB(TipoPeca.MEMORIA, Montagem::memoriaGb),
    PENTES(TipoPeca.MEMORIA, m -> m.memoria().getPentes() * m.kitsDeMemoria()),
    VIDEO_GB(TipoPeca.PLACA_DE_VIDEO, m -> m.placaDeVideo() == null ? 0 : m.placaDeVideo().getVramGb()),
    SSD_GB(TipoPeca.ARMAZENAMENTO, m -> m.armazenamento().getCapacidadeGb()),
    FONTE_ECONOMICA(TipoPeca.FONTE, m -> m.fonte().ehEconomica() ? 1 : 0),
    VENTOINHAS(TipoPeca.GABINETE, Montagem::ventoinhas);

    private final TipoPeca peca;
    private final ToIntFunction<Montagem> medida;

    Exigencia(TipoPeca peca, ToIntFunction<Montagem> medida) {
        this.peca = peca;
        this.medida = medida;
    }

    /** A peça que, depois de escolhida, já permite medir. */
    TipoPeca peca() {
        return peca;
    }

    int medir(Montagem montagem) {
        return medida.applyAsInt(montagem);
    }
}

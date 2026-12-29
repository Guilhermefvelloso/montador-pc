package com.montadorpc.sugestao;

import static com.montadorpc.sugestao.Exigencia.FONTE_ECONOMICA;
import static com.montadorpc.sugestao.Exigencia.MEMORIA_GB;
import static com.montadorpc.sugestao.Exigencia.SSD_GB;
import static com.montadorpc.sugestao.Exigencia.VENTOINHAS;
import static com.montadorpc.sugestao.Exigencia.VIDEO_GB;

import java.util.List;

import com.montadorpc.montagem.Montagem;
import com.montadorpc.peca.TipoPeca;
import com.montadorpc.sugestao.Passo.Exigir;
import com.montadorpc.sugestao.Passo.MelhorPeca;

/**
 * Para que o PC vai servir. Cada uso tem o mínimo aceitável e as melhorias, na ordem em que
 * fazem diferença: o que vem primeiro leva o dinheiro primeiro.
 */
public enum Uso {

    /** O SSD de 1 TB vem dos jogos: só o CS2 pede 85 GB (docs/fontes.md). */
    JOGOS_LEVES(
            Pedido.BASICO.exigindo(SSD_GB, 1000),
            new MelhorPeca(TipoPeca.PLACA_DE_VIDEO, 35),
            new MelhorPeca(TipoPeca.PROCESSADOR, 35),
            new Exigir(MEMORIA_GB, 32),
            new Exigir(VENTOINHAS, 3),
            new Exigir(SSD_GB, 2000),
            new Exigir(FONTE_ECONOMICA, 1)) {

        @Override
        String motivo(Montagem m) {
            if (m.placaDeVideo() == null) {
                return "O %s já tem vídeo integrado, que atende o mínimo pedido por jogos como CS2. Com esse valor, uma placa de vídeo separada não coube; dá para colocar uma depois."
                        .formatted(m.processador().getNome());
            }
            return "Jogos leves não pedem a placa de vídeo mais cara, então o dinheiro foi dividido entre a %s e o %s, sem esquecer %s de memória e SSD de %s."
                    .formatted(m.placaDeVideo().getNome(), m.processador().getNome(), memoria(m), ssd(m));
        }
    },

    JOGOS_PESADOS(
            Pedido.BASICO.exigindo(SSD_GB, 1000).exigindo(VIDEO_GB, 8),
            new MelhorPeca(TipoPeca.PLACA_DE_VIDEO, 50),
            new Exigir(MEMORIA_GB, 32),
            new Exigir(VENTOINHAS, 3),
            new MelhorPeca(TipoPeca.PROCESSADOR, 25),
            new Exigir(SSD_GB, 2000),
            new Exigir(FONTE_ECONOMICA, 1)) {

        @Override
        String motivo(Montagem m) {
            return "Em jogos pesados, a placa de vídeo é o que mais conta, por isso ela veio primeiro: a %s está entre as mais fortes que cabem em metade do orçamento. O %s, os %s de memória e o SSD de %s vieram com o que restou."
                    .formatted(m.placaDeVideo().getNome(), m.processador().getNome(), memoria(m), ssd(m));
        }
    },

    ESTUDO_E_TRABALHO(
            Pedido.BASICO.sem(TipoPeca.PLACA_DE_VIDEO),
            new Exigir(SSD_GB, 1000),
            new MelhorPeca(TipoPeca.PROCESSADOR, 35),
            new Exigir(MEMORIA_GB, 32),
            new Exigir(SSD_GB, 2000),
            new Exigir(FONTE_ECONOMICA, 1)) {

        @Override
        String motivo(Montagem m) {
            return "Para estudo e trabalho, o vídeo integrado do processador dá conta, então a placa de vídeo ficou de fora. O dinheiro foi para o que deixa o dia a dia mais rápido: o %s, %s de memória e SSD de %s."
                    .formatted(m.processador().getNome(), memoria(m), ssd(m));
        }
    };

    private final Pedido minimo;
    private final List<Passo> passos;

    Uso(Pedido minimo, Passo... passos) {
        this.minimo = minimo;
        this.passos = List.of(passos);
    }

    Pedido minimo() {
        return minimo;
    }

    List<Passo> passos() {
        return passos;
    }

    /** Por que as peças principais foram escolhidas. Só vale o que a escolha levou em conta de verdade. */
    abstract String motivo(Montagem m);

    private static String memoria(Montagem m) {
        return m.memoriaGb() + " GB";
    }

    private static String ssd(Montagem m) {
        int gb = m.armazenamento().getCapacidadeGb();
        return gb < 1000 ? gb + " GB" : gb / 1000 + " TB";
    }
}

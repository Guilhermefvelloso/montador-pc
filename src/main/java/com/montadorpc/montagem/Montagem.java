package com.montadorpc.montagem;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import com.montadorpc.peca.Armazenamento;
import com.montadorpc.peca.Fonte;
import com.montadorpc.peca.Gabinete;
import com.montadorpc.peca.Memoria;
import com.montadorpc.peca.Peca;
import com.montadorpc.peca.PlacaDeVideo;
import com.montadorpc.peca.PlacaMae;
import com.montadorpc.peca.Processador;
import com.montadorpc.peca.TipoPeca;
import com.montadorpc.peca.Ventoinha;

/**
 * O PC que está sendo montado. Peça nula significa "ainda não escolhida".
 * É imutável: trocar uma peça devolve outra montagem.
 */
public record Montagem(
        Processador processador,
        PlacaMae placaMae,
        Memoria memoria,
        int kitsDeMemoria,
        PlacaDeVideo placaDeVideo,
        Armazenamento armazenamento,
        Fonte fonte,
        Gabinete gabinete,
        Ventoinha ventoinha) {

    /** Placa-mãe, memória, SSD e ventoinhas: estimativa fixa somada ao consumo. */
    static final int RESTO_DO_PC_WATTS = 75;

    /** Folga para picos e para a fonte não trabalhar no limite. */
    static final double FOLGA = 1.4;

    public static Montagem vazia() {
        return new Montagem(null, null, null, 1, null, null, null, null, null);
    }

    public Montagem com(Peca peca) {
        return switch (peca) {
            case Processador p -> new Montagem(p, placaMae, memoria, kitsDeMemoria,
                    placaDeVideo, armazenamento, fonte, gabinete, ventoinha);
            case PlacaMae p -> new Montagem(processador, p, memoria, kitsDeMemoria,
                    placaDeVideo, armazenamento, fonte, gabinete, ventoinha);
            case Memoria p -> new Montagem(processador, placaMae, p, kitsDeMemoria,
                    placaDeVideo, armazenamento, fonte, gabinete, ventoinha);
            case PlacaDeVideo p -> new Montagem(processador, placaMae, memoria, kitsDeMemoria,
                    p, armazenamento, fonte, gabinete, ventoinha);
            case Armazenamento p -> new Montagem(processador, placaMae, memoria, kitsDeMemoria,
                    placaDeVideo, p, fonte, gabinete, ventoinha);
            case Fonte p -> new Montagem(processador, placaMae, memoria, kitsDeMemoria,
                    placaDeVideo, armazenamento, p, gabinete, ventoinha);
            case Gabinete p -> new Montagem(processador, placaMae, memoria, kitsDeMemoria,
                    placaDeVideo, armazenamento, fonte, p, ventoinha);
            case Ventoinha p -> new Montagem(processador, placaMae, memoria, kitsDeMemoria,
                    placaDeVideo, armazenamento, fonte, gabinete, p);
            default -> throw new IllegalArgumentException("Tipo de peça desconhecido: " + peca);
        };
    }

    public Montagem comKitsDeMemoria(int kits) {
        return new Montagem(processador, placaMae, memoria, kits,
                placaDeVideo, armazenamento, fonte, gabinete, ventoinha);
    }

    public BigDecimal total() {
        BigDecimal soma = pecas().map(Peca::getPreco).reduce(BigDecimal.ZERO, BigDecimal::add);
        return memoria == null ? soma
                : soma.add(memoria.getPreco().multiply(BigDecimal.valueOf(kitsDeMemoria - 1L)));
    }

    public int memoriaGb() {
        return memoria == null ? 0 : memoria.capacidadeGb() * kitsDeMemoria;
    }

    /** As que já vêm no gabinete mais as do pacote escolhido. */
    public int ventoinhas() {
        return (gabinete == null ? 0 : gabinete.getVentoinhas()) + (ventoinha == null ? 0 : ventoinha.getQuantidade());
    }

    /** Consumo estimado em carga; zero enquanto não há processador nem placa de vídeo. */
    public int consumoWatts() {
        if (processador == null && placaDeVideo == null) {
            return 0;
        }
        return RESTO_DO_PC_WATTS
                + (processador == null ? 0 : processador.getConsumoWatts())
                + (placaDeVideo == null ? 0 : placaDeVideo.getConsumoWatts());
    }

    /**
     * Consumo com folga, arredondado para cima de 50 em 50 W, e nunca abaixo do mínimo que a
     * fabricante pede para a placa de vídeo.
     */
    public int fonteRecomendadaWatts() {
        int comFolga = (int) Math.ceil(consumoWatts() * FOLGA / 50) * 50;
        return placaDeVideo == null ? comFolga : Math.max(comFolga, placaDeVideo.getFonteMinimaWatts());
    }

    /**
     * A placa de vídeo só é dispensável quando o processador tem vídeo integrado.
     * Ventoinha não entra: a maioria dos gabinetes já vem com alguma.
     */
    public List<TipoPeca> faltando() {
        List<TipoPeca> falta = new ArrayList<>();
        if (processador == null) falta.add(TipoPeca.PROCESSADOR);
        if (placaMae == null) falta.add(TipoPeca.PLACA_MAE);
        if (memoria == null) falta.add(TipoPeca.MEMORIA);
        if (placaDeVideo == null && !(processador != null && processador.temVideoIntegrado())) {
            falta.add(TipoPeca.PLACA_DE_VIDEO);
        }
        if (armazenamento == null) falta.add(TipoPeca.ARMAZENAMENTO);
        if (fonte == null) falta.add(TipoPeca.FONTE);
        if (gabinete == null) falta.add(TipoPeca.GABINETE);
        return falta;
    }

    public Stream<Peca> pecas() {
        return Stream.<Peca>of(processador, placaMae, memoria, placaDeVideo, armazenamento, fonte, gabinete,
                        ventoinha)
                .filter(Objects::nonNull);
    }
}

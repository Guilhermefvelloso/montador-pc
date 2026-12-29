package com.montadorpc.montagem.regras;

import java.util.Optional;

import com.montadorpc.montagem.Montagem;
import com.montadorpc.montagem.Problema;
import com.montadorpc.montagem.RegraDeCompatibilidade;
import com.montadorpc.peca.TipoPeca;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Abaixo do consumo é erro; sem folga ou abaixo do mínimo da placa de vídeo é aviso. */
@Component
@Order(6)
class PotenciaDaFonteRegra implements RegraDeCompatibilidade {

    private static final TipoPeca[] ENVOLVIDAS = {
            TipoPeca.FONTE, TipoPeca.PROCESSADOR, TipoPeca.PLACA_DE_VIDEO};

    @Override
    public Optional<Problema> verificar(Montagem m) {
        if (m.fonte() == null) {
            return Optional.empty();
        }
        int potencia = m.fonte().getPotenciaWatts();
        if (potencia < m.consumoWatts()) {
            return Optional.of(Problema.erro("A fonte é fraca demais",
                    "O PC pode puxar cerca de %d W e a fonte entrega %d W."
                            .formatted(m.consumoWatts(), potencia), ENVOLVIDAS));
        }
        if (potencia < m.fonteRecomendadaWatts()) {
            return Optional.of(Problema.aviso("A fonte está no limite",
                    "A fonte aguenta, mas %s. O recomendado é %d W ou mais."
                            .formatted(abaixoDoMinimo(m, potencia)
                                            ? "fica abaixo do mínimo que a fabricante da placa de vídeo pede"
                                            : "com pouca folga",
                                    m.fonteRecomendadaWatts()), ENVOLVIDAS));
        }
        return Optional.empty();
    }

    private static boolean abaixoDoMinimo(Montagem m, int potencia) {
        return m.placaDeVideo() != null && potencia < m.placaDeVideo().getFonteMinimaWatts();
    }
}

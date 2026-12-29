package com.montadorpc.montagem.regras;

import java.util.Optional;

import com.montadorpc.montagem.Montagem;
import com.montadorpc.montagem.Problema;
import com.montadorpc.montagem.RegraDeCompatibilidade;
import com.montadorpc.peca.TipoPeca;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** A placa de vídeo não pode ser mais comprida que o espaço do gabinete. */
@Component
@Order(9)
class ComprimentoDoVideoRegra implements RegraDeCompatibilidade {

    @Override
    public Optional<Problema> verificar(Montagem m) {
        if (m.gabinete() == null || m.placaDeVideo() == null
                || m.placaDeVideo().getComprimentoMm() <= m.gabinete().getVideoMaximoMm()) {
            return Optional.empty();
        }
        return Optional.of(Problema.erro("A placa de vídeo não cabe no gabinete",
                "Ela tem cerca de %d mm e o gabinete aceita até %d mm."
                        .formatted(m.placaDeVideo().getComprimentoMm(), m.gabinete().getVideoMaximoMm()),
                TipoPeca.GABINETE, TipoPeca.PLACA_DE_VIDEO));
    }
}

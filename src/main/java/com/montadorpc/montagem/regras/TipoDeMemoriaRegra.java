package com.montadorpc.montagem.regras;

import java.util.Optional;

import com.montadorpc.montagem.Montagem;
import com.montadorpc.montagem.Problema;
import com.montadorpc.montagem.RegraDeCompatibilidade;
import com.montadorpc.peca.TipoPeca;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** DDR4 e DDR5 têm encaixes diferentes. */
@Component
@Order(3)
class TipoDeMemoriaRegra implements RegraDeCompatibilidade {

    @Override
    public Optional<Problema> verificar(Montagem m) {
        if (m.memoria() == null || m.placaMae() == null
                || m.memoria().getTipoMemoria().equals(m.placaMae().getTipoMemoria())) {
            return Optional.empty();
        }
        return Optional.of(Problema.erro("A memória não encaixa",
                "A memória é %s e a placa-mãe só aceita %s."
                        .formatted(m.memoria().getTipoMemoria(), m.placaMae().getTipoMemoria()),
                TipoPeca.MEMORIA, TipoPeca.PLACA_MAE));
    }
}

package com.montadorpc.montagem.regras;

import java.util.Optional;

import com.montadorpc.montagem.Montagem;
import com.montadorpc.montagem.Problema;
import com.montadorpc.montagem.RegraDeCompatibilidade;
import com.montadorpc.peca.TipoPeca;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** A placa-mãe precisa caber no gabinete. */
@Component
@Order(8)
class TamanhoDaPlacaMaeRegra implements RegraDeCompatibilidade {

    @Override
    public Optional<Problema> verificar(Montagem m) {
        if (m.gabinete() == null || m.placaMae() == null
                || m.gabinete().aceita(m.placaMae().getFormato())) {
            return Optional.empty();
        }
        return Optional.of(Problema.erro("A placa-mãe não cabe no gabinete",
                "A placa-mãe é %s, grande demais para esse gabinete."
                        .formatted(m.placaMae().getFormato()),
                TipoPeca.GABINETE, TipoPeca.PLACA_MAE));
    }
}

package com.montadorpc.montagem.regras;

import java.util.Optional;

import com.montadorpc.montagem.Montagem;
import com.montadorpc.montagem.Problema;
import com.montadorpc.montagem.RegraDeCompatibilidade;
import com.montadorpc.peca.TipoPeca;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Não dá para colocar mais pentes do que a placa-mãe tem de slots. */
@Component
@Order(4)
class SlotsDeMemoriaRegra implements RegraDeCompatibilidade {

    @Override
    public Optional<Problema> verificar(Montagem m) {
        if (m.memoria() == null || m.placaMae() == null) {
            return Optional.empty();
        }
        int pentes = m.memoria().getPentes() * m.kitsDeMemoria();
        if (pentes <= m.placaMae().getSlotsMemoria()) {
            return Optional.empty();
        }
        return Optional.of(Problema.erro("Faltam slots de memória",
                "São %d pentes e a placa-mãe tem %d slots."
                        .formatted(pentes, m.placaMae().getSlotsMemoria()),
                TipoPeca.MEMORIA, TipoPeca.PLACA_MAE));
    }
}

package com.montadorpc.montagem.regras;

import java.util.Optional;

import com.montadorpc.montagem.Montagem;
import com.montadorpc.montagem.Problema;
import com.montadorpc.montagem.RegraDeCompatibilidade;
import com.montadorpc.peca.TipoPeca;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Cada placa-mãe tem um limite de memória total. */
@Component
@Order(5)
class CapacidadeDeMemoriaRegra implements RegraDeCompatibilidade {

    @Override
    public Optional<Problema> verificar(Montagem m) {
        if (m.memoria() == null || m.placaMae() == null) {
            return Optional.empty();
        }
        int total = m.memoria().capacidadeGb() * m.kitsDeMemoria();
        if (total <= m.placaMae().getMemoriaMaximaGb()) {
            return Optional.empty();
        }
        return Optional.of(Problema.erro("Memória acima do limite",
                "São %d GB e a placa-mãe aceita até %d GB."
                        .formatted(total, m.placaMae().getMemoriaMaximaGb()),
                TipoPeca.MEMORIA, TipoPeca.PLACA_MAE));
    }
}

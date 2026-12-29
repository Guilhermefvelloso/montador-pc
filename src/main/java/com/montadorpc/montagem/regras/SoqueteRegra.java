package com.montadorpc.montagem.regras;

import java.util.Optional;

import com.montadorpc.montagem.Montagem;
import com.montadorpc.montagem.Problema;
import com.montadorpc.montagem.RegraDeCompatibilidade;
import com.montadorpc.peca.TipoPeca;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** O processador só encaixa em placa-mãe com o mesmo soquete. */
@Component
@Order(1)
class SoqueteRegra implements RegraDeCompatibilidade {

    @Override
    public Optional<Problema> verificar(Montagem m) {
        if (m.processador() == null || m.placaMae() == null
                || m.processador().getSoquete().equals(m.placaMae().getSoquete())) {
            return Optional.empty();
        }
        return Optional.of(Problema.erro("O processador não encaixa",
                "O processador usa soquete %s e a placa-mãe é %s."
                        .formatted(m.processador().getSoquete(), m.placaMae().getSoquete()),
                TipoPeca.PROCESSADOR, TipoPeca.PLACA_MAE));
    }
}

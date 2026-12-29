package com.montadorpc.montagem.regras;

import java.util.Optional;

import com.montadorpc.montagem.Montagem;
import com.montadorpc.montagem.Problema;
import com.montadorpc.montagem.RegraDeCompatibilidade;
import com.montadorpc.peca.TipoPeca;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Placa mais antiga que o processador pode não ligar sem atualizar a BIOS. */
@Component
@Order(2)
class BiosRegra implements RegraDeCompatibilidade {

    @Override
    public Optional<Problema> verificar(Montagem m) {
        if (m.processador() == null || m.placaMae() == null
                || !m.processador().getSoquete().equals(m.placaMae().getSoquete())
                || !m.processador().podePrecisarDeBios(m.placaMae().getChipset())) {
            return Optional.empty();
        }
        return Optional.of(Problema.aviso("Pode precisar atualizar a BIOS",
                "O chipset %s saiu antes desse processador. Confirme com a loja se a BIOS já vem atualizada."
                        .formatted(m.placaMae().getChipset()),
                TipoPeca.PROCESSADOR, TipoPeca.PLACA_MAE));
    }
}

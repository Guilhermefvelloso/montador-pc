package com.montadorpc.montagem.regras;

import java.util.Optional;

import com.montadorpc.montagem.Montagem;
import com.montadorpc.montagem.Problema;
import com.montadorpc.montagem.RegraDeCompatibilidade;
import com.montadorpc.peca.TipoPeca;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Alguns gabinetes são vendidos sem ventoinha: o PC liga, mas esquenta. */
@Component
@Order(10)
class VentilacaoRegra implements RegraDeCompatibilidade {

    @Override
    public Optional<Problema> verificar(Montagem m) {
        if (m.gabinete() == null || m.gabinete().getVentoinhas() > 0 || m.ventoinha() != null) {
            return Optional.empty();
        }
        return Optional.of(Problema.aviso("Faltam as ventoinhas",
                "O %s vem sem nenhuma. Escolha um kit para o ar circular e o PC não esquentar."
                        .formatted(m.gabinete().getNome()), TipoPeca.GABINETE, TipoPeca.VENTOINHA));
    }
}

package com.montadorpc.montagem.regras;

import java.util.Optional;

import com.montadorpc.montagem.Montagem;
import com.montadorpc.montagem.Problema;
import com.montadorpc.montagem.RegraDeCompatibilidade;
import com.montadorpc.peca.TipoPeca;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** Um SSD NVMe mais novo que o slot M.2 funciona, só que limitado à velocidade do slot. */
@Component
@Order(7)
class VelocidadeDoSsdRegra implements RegraDeCompatibilidade {

    @Override
    public Optional<Problema> verificar(Montagem m) {
        if (m.armazenamento() == null || m.placaMae() == null || !m.armazenamento().usaSlotM2()
                || m.armazenamento().getPcieGeracao() <= m.placaMae().getM2Geracao()) {
            return Optional.empty();
        }
        return Optional.of(Problema.aviso("O SSD vai rodar mais devagar",
                "O SSD é PCIe %d.0 e o slot da placa-mãe é %d.0. Funciona, mas abaixo da velocidade máxima."
                        .formatted(m.armazenamento().getPcieGeracao(), m.placaMae().getM2Geracao()),
                TipoPeca.ARMAZENAMENTO, TipoPeca.PLACA_MAE));
    }
}

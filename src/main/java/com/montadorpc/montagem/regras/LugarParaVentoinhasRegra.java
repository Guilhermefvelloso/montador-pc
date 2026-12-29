package com.montadorpc.montagem.regras;

import java.util.Optional;

import com.montadorpc.montagem.Montagem;
import com.montadorpc.montagem.Problema;
import com.montadorpc.montagem.RegraDeCompatibilidade;
import com.montadorpc.peca.Gabinete;
import com.montadorpc.peca.TipoPeca;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/** O gabinete tem um número certo de lugares para ventoinha. As que sobram do kit ficam na caixa. */
@Component
@Order(11)
class LugarParaVentoinhasRegra implements RegraDeCompatibilidade {

    @Override
    public Optional<Problema> verificar(Montagem m) {
        if (m.gabinete() == null || m.ventoinha() == null
                || m.ventoinhas() <= m.gabinete().getVentoinhasMaximo()) {
            return Optional.empty();
        }
        return Optional.of(Problema.aviso("As ventoinhas não cabem todas", mensagem(m.gabinete()),
                TipoPeca.VENTOINHA, TipoPeca.GABINETE));
    }

    private static String mensagem(Gabinete gabinete) {
        int livres = gabinete.getVentoinhasMaximo() - gabinete.getVentoinhas();
        return "O %s tem lugar para %d%s. Do kit, %s.".formatted(
                gabinete.getNome(), gabinete.getVentoinhasMaximo(),
                gabinete.getVentoinhas() == 0 ? "" : " e já vem com " + gabinete.getVentoinhas(),
                switch (livres) {
                    case 0 -> "nenhuma cabe";
                    case 1 -> "só cabe 1";
                    default -> "só cabem " + livres;
                });
    }
}

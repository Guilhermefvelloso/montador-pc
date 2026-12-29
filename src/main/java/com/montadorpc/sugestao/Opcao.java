package com.montadorpc.sugestao;

import java.math.BigDecimal;

import com.montadorpc.montagem.Montagem;
import com.montadorpc.peca.Memoria;
import com.montadorpc.peca.Peca;

/** Uma escolha possível para um lugar do PC: a peça e quantas dela, ou nenhuma. */
record Opcao(Peca peca, int quantidade) {

    static final Opcao NENHUMA = new Opcao(null, 0);

    BigDecimal preco() {
        return peca == null ? BigDecimal.ZERO : peca.getPreco().multiply(BigDecimal.valueOf(quantidade));
    }

    Montagem colocarEm(Montagem montagem) {
        if (peca == null) {
            return montagem;
        }
        return peca instanceof Memoria ? montagem.com(peca).comKitsDeMemoria(quantidade) : montagem.com(peca);
    }
}

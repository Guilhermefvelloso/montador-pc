package com.montadorpc.sugestao;

import com.montadorpc.peca.TipoPeca;

/** Uma melhoria a tentar enquanto sobra dinheiro. */
sealed interface Passo {

    /** Coloca a peça mais forte que custe até uma parte do orçamento. */
    record MelhorPeca(TipoPeca tipo, int porcentoDoOrcamento) implements Passo {
    }

    /** Passa a exigir mais de alguma coisa, como 32 GB de memória. */
    record Exigir(Exigencia exigencia, int minimo) implements Passo {
    }
}

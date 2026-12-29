package com.montadorpc.sugestao;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.montadorpc.montagem.Montagem;
import com.montadorpc.montagem.Selecao;
import com.montadorpc.montagem.Verificador;
import com.montadorpc.peca.Peca;
import com.montadorpc.peca.TipoPeca;

/**
 * Acha a montagem completa mais barata que atende a um pedido. Escolhe uma peça por vez, da mais
 * barata para a mais cara, e confere a montagem a cada escolha. Quando um caminho fica incompatível
 * ou caro demais, ele é abandonado ali, e por isso não é preciso testar todas as combinações.
 */
class MontagemMaisBarata {

    /** As ventoinhas vêm antes do gabinete, porque é com ele que se sabe se o ar circula. */
    private static final List<TipoPeca> ORDEM = List.of(TipoPeca.PROCESSADOR, TipoPeca.PLACA_MAE,
            TipoPeca.MEMORIA, TipoPeca.PLACA_DE_VIDEO, TipoPeca.ARMAZENAMENTO, TipoPeca.FONTE,
            TipoPeca.VENTOINHA, TipoPeca.GABINETE);

    private final List<Peca> catalogo;
    private final Map<TipoPeca, List<Opcao>> opcoes;
    private final Verificador verificador;

    MontagemMaisBarata(List<Peca> catalogo, Verificador verificador) {
        this.catalogo = catalogo;
        this.verificador = verificador;
        this.opcoes = ORDEM.stream().collect(Collectors.toMap(Function.identity(), this::opcoesDe));
    }

    /** Vazio quando nada que atende ao pedido cabe no limite. */
    Optional<Montagem> procurar(Pedido pedido, BigDecimal limite) {
        Busca busca = new Busca(pedido, limite);
        busca.escolher(0, Montagem.vazia());
        return Optional.ofNullable(busca.melhor);
    }

    Stream<Peca> pecas(TipoPeca tipo) {
        return catalogo.stream().filter(p -> p.getTipo() == tipo);
    }

    private List<Opcao> opcoesDe(TipoPeca tipo) {
        int maximo = tipo == TipoPeca.MEMORIA ? Selecao.MAXIMO_DE_KITS : 1;
        Stream<Opcao> pecas = pecas(tipo)
                .flatMap(p -> IntStream.rangeClosed(1, maximo).mapToObj(n -> new Opcao(p, n)));
        return Stream.concat(Stream.of(Opcao.NENHUMA), pecas).sorted(Comparator.comparing(Opcao::preco)).toList();
    }

    private final class Busca {

        private final Pedido pedido;
        private BigDecimal limite;
        private Montagem melhor;

        private Busca(Pedido pedido, BigDecimal limite) {
            this.pedido = pedido;
            this.limite = limite;
        }

        private void escolher(int passo, Montagem montagem) {
            if (passo == ORDEM.size()) {
                melhor = montagem;
                limite = montagem.total();
                return;
            }
            TipoPeca tipo = ORDEM.get(passo);
            Opcao decidida = pedido.decididas().get(tipo);
            for (Opcao opcao : decidida != null ? List.of(decidida) : opcoes.get(tipo)) {
                Montagem proxima = opcao.colocarEm(montagem);
                if (passouDoLimite(proxima.total())) {
                    return; // as próximas opções são ainda mais caras
                }
                if (pedido.aceita(proxima, tipo, verificador.verificar(proxima))) {
                    escolher(passo + 1, proxima);
                }
            }
        }

        /** Depois da primeira montagem, só interessa uma que custe menos. */
        private boolean passouDoLimite(BigDecimal total) {
            return total.compareTo(limite) > (melhor == null ? 0 : -1);
        }
    }
}

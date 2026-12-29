package com.montadorpc.sugestao;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.montadorpc.montagem.Montagem;
import com.montadorpc.montagem.MontagemService;
import com.montadorpc.montagem.Verificador;
import com.montadorpc.peca.Catalogo;
import com.montadorpc.peca.ComPassmark;
import com.montadorpc.peca.Peca;
import com.montadorpc.peca.TipoPeca;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Sugere uma montagem completa para um orçamento. Parte da mais barata que serve para o uso e
 * tenta melhorar uma coisa por vez. Uma melhoria só fica se ainda existir uma montagem inteira,
 * compatível e dentro do orçamento, então a sugestão nunca precisa ser remendada no fim.
 */
@Service
public class SugestaoService {

    private static final BigDecimal SEM_LIMITE = new BigDecimal("1000000000");

    /** Média de teste não é exata: quem chega a 90% da mais forte conta como empate. */
    private static final double EMPATE = 0.9;

    private final Catalogo catalogo;
    private final Verificador verificador;
    private final MontagemService montagens;

    public SugestaoService(Catalogo catalogo, Verificador verificador, MontagemService montagens) {
        this.catalogo = catalogo;
        this.verificador = verificador;
        this.montagens = montagens;
    }

    public SugestaoResponse sugerir(Uso uso, BigDecimal orcamento) {
        MontagemMaisBarata busca = new MontagemMaisBarata(catalogo.listar(null), verificador);
        BigDecimal valorMinimo = busca.procurar(uso.minimo().aceitandoAvisos(), SEM_LIMITE)
                .map(Montagem::total)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                        "O catálogo não tem peças para um PC completo para esse uso."));
        if (valorMinimo.compareTo(orcamento) > 0) {
            return SugestaoResponse.semDinheiro(uso, orcamento, valorMinimo);
        }
        Montagem montagem = montar(uso, orcamento, busca);
        return new SugestaoResponse(uso, orcamento, valorMinimo, montagens.conferir(montagem),
                orcamento.subtract(montagem.total()), uso.motivo(montagem),
                montagem.equals(montar(uso, SEM_LIMITE, busca)));
    }

    private Montagem montar(Uso uso, BigDecimal orcamento, MontagemMaisBarata busca) {
        Pedido pedido = uso.minimo();
        if (busca.procurar(pedido, orcamento).isEmpty()) {
            pedido = pedido.aceitandoAvisos(); // só quando o dinheiro não dá para evitar o aviso
        }
        for (Passo passo : uso.passos()) {
            pedido = melhorar(pedido, passo, orcamento, busca);
        }
        return busca.procurar(pedido, orcamento).orElseThrow();
    }

    /** O pedido com a melhoria ou, se ela não couber no orçamento, o mesmo de antes. */
    private Pedido melhorar(Pedido pedido, Passo passo, BigDecimal orcamento, MontagemMaisBarata busca) {
        return switch (passo) {
            case Passo.Exigir(Exigencia exigencia, int minimo) -> {
                Pedido maior = pedido.exigindo(exigencia, minimo);
                yield busca.procurar(maior, orcamento).isPresent() ? maior : pedido;
            }
            case Passo.MelhorPeca(TipoPeca tipo, int porcento) -> {
                BigDecimal teto = orcamento.multiply(BigDecimal.valueOf(porcento, 2));
                List<Candidata> cabem = busca.pecas(tipo)
                        .filter(peca -> peca.getPreco().compareTo(teto) <= 0)
                        .flatMap(peca -> busca.procurar(pedido.com(peca), orcamento).stream()
                                .map(montagem -> new Candidata(peca, montagem)))
                        .toList();
                yield maisForte(cabem).map(pedido::com).orElse(pedido);
            }
        };
    }

    /** No empate, vale mais memória de vídeo e, depois, a montagem mais barata. */
    private static Optional<Peca> maisForte(List<Candidata> candidatas) {
        double corte = candidatas.stream().mapToInt(Candidata::passmark).max().orElse(0) * EMPATE;
        return candidatas.stream()
                .filter(c -> c.passmark() >= corte)
                .min(Comparator.<Candidata>comparingInt(c -> -Exigencia.VIDEO_GB.medir(c.montagem()))
                        .thenComparing(c -> c.montagem().total()))
                .map(Candidata::peca);
    }

    /** Uma peça e a montagem mais barata que dá para fazer com ela. */
    private record Candidata(Peca peca, Montagem montagem) {

        int passmark() {
            return ((ComPassmark) peca).getPassmark();
        }
    }
}

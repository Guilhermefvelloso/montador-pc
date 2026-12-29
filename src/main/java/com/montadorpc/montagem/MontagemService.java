package com.montadorpc.montagem;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.montadorpc.peca.Catalogo;
import com.montadorpc.peca.Peca;
import com.montadorpc.peca.PecaResponse;
import com.montadorpc.peca.TipoPeca;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class MontagemService {

    private final Catalogo catalogo;
    private final Verificador verificador;

    public MontagemService(Catalogo catalogo, Verificador verificador) {
        this.catalogo = catalogo;
        this.verificador = verificador;
    }

    public MontagemResponse verificar(Selecao selecao) {
        return conferir(montar(selecao));
    }

    /** Testa cada peça do tipo na montagem e conta só os problemas que ela causaria. */
    public List<OpcaoResponse> opcoes(TipoPeca tipo, Selecao selecao) {
        Montagem montagem = montar(selecao);
        return catalogo.listar(tipo).stream().map(peca -> {
            List<Problema> problemas = verificador.verificar(montagem.com(peca)).stream()
                    .filter(p -> p.pecas().contains(tipo))
                    .toList();
            return new OpcaoResponse(PecaResponse.de(peca), Situacao.de(problemas), problemas);
        }).toList();
    }

    public List<MontagemProntaResponse> prontas() {
        MontagemPronta[] prontas = MontagemPronta.values();
        List<MontagemGuardada> conferidas = conferirGuardadas(Stream.of(prontas).map(MontagemPronta::selecao).toList());
        return IntStream.range(0, prontas.length)
                .mapToObj(i -> new MontagemProntaResponse(prontas[i].nome(), prontas[i].para(),
                        conferidas.get(i).montagem()))
                .toList();
    }

    /**
     * Confere seleções guardadas. Uma peça pode ter saído do catálogo depois que a
     * montagem foi salva: em vez de dar erro, ela abre sem a peça e diz qual falta.
     */
    public List<MontagemGuardada> conferirGuardadas(List<Selecao> selecoes) {
        Map<String, Peca> pecas = catalogo.buscarTodas(
                selecoes.stream().flatMap(s -> s.codigos().values().stream()).distinct().toList());
        return selecoes.stream().map(selecao -> {
            Montagem montagem = Montagem.vazia().comKitsDeMemoria(selecao.kits());
            List<ForaDoCatalogo> fora = new ArrayList<>();
            for (var escolha : selecao.codigos().entrySet()) {
                Peca peca = pecas.get(escolha.getValue());
                if (peca == null) {
                    fora.add(new ForaDoCatalogo(escolha.getKey(), escolha.getValue()));
                } else {
                    montagem = montagem.com(peca);
                }
            }
            return new MontagemGuardada(conferir(montagem), fora);
        }).toList();
    }

    private MontagemResponse conferir(Montagem montagem) {
        return MontagemResponse.de(montagem, verificador.verificar(montagem));
    }

    private Montagem montar(Selecao selecao) {
        Montagem montagem = Montagem.vazia().comKitsDeMemoria(selecao.kits());
        for (var escolha : selecao.codigos().entrySet()) {
            montagem = incluir(montagem, escolha.getKey(), escolha.getValue());
        }
        return montagem;
    }

    private Montagem incluir(Montagem montagem, TipoPeca esperado, String codigo) {
        Peca peca = catalogo.buscar(codigo);
        if (peca.getTipo() != esperado) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "A peça \"" + codigo + "\" foi enviada no lugar errado da montagem.");
        }
        return montagem.com(peca);
    }

    /** O que ainda existe de uma montagem guardada, já conferido, e o que saiu do catálogo. */
    public record MontagemGuardada(MontagemResponse montagem, List<ForaDoCatalogo> foraDoCatalogo) {
    }

    public record ForaDoCatalogo(TipoPeca tipo, String codigo) {
    }
}

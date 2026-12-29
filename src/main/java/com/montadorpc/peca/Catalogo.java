package com.montadorpc.peca;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class Catalogo {

    private final PecaRepository pecas;

    public Catalogo(PecaRepository pecas) {
        this.pecas = pecas;
    }

    /** Peças da mais barata para a mais cara; tipo nulo traz todas. */
    public List<Peca> listar(TipoPeca tipo) {
        return tipo == null ? pecas.findAllByOrderByPrecoAscIdAsc() : pecas.listarPorClasse(classeDe(tipo));
    }

    public Peca buscar(String codigo) {
        return pecas.findByCodigo(codigo).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "A peça \"" + codigo + "\" não existe no catálogo."));
    }

    /** As peças que existem, pelo código. Código que não existe fica de fora. */
    public Map<String, Peca> buscarTodas(Collection<String> codigos) {
        return pecas.findAllByCodigoIn(codigos).stream().collect(Collectors.toMap(Peca::getCodigo, Function.identity()));
    }

    private static Class<? extends Peca> classeDe(TipoPeca tipo) {
        return switch (tipo) {
            case PROCESSADOR -> Processador.class;
            case PLACA_MAE -> PlacaMae.class;
            case MEMORIA -> Memoria.class;
            case PLACA_DE_VIDEO -> PlacaDeVideo.class;
            case ARMAZENAMENTO -> Armazenamento.class;
            case FONTE -> Fonte.class;
            case GABINETE -> Gabinete.class;
            case VENTOINHA -> Ventoinha.class;
        };
    }
}

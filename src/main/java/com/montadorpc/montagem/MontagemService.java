package com.montadorpc.montagem;

import java.util.List;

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

    public MontagemResponse verificar(SelecaoRequest selecao) {
        Montagem montagem = montar(selecao);
        return MontagemResponse.de(montagem, verificador.verificar(montagem));
    }

    /** Testa cada peça do tipo na montagem e conta só os problemas que ela causaria. */
    public List<OpcaoResponse> opcoes(TipoPeca tipo, SelecaoRequest selecao) {
        Montagem montagem = montar(selecao);
        return catalogo.listar(tipo).stream().map(peca -> {
            List<Problema> problemas = verificador.verificar(montagem.com(peca)).stream()
                    .filter(p -> p.pecas().contains(tipo))
                    .toList();
            return new OpcaoResponse(PecaResponse.de(peca), Situacao.de(problemas), problemas);
        }).toList();
    }

    private Montagem montar(SelecaoRequest s) {
        Montagem m = Montagem.vazia().comKitsDeMemoria(s.kits() == null ? 1 : s.kits());
        m = incluir(m, TipoPeca.PROCESSADOR, s.processador());
        m = incluir(m, TipoPeca.PLACA_MAE, s.placaMae());
        m = incluir(m, TipoPeca.MEMORIA, s.memoria());
        m = incluir(m, TipoPeca.PLACA_DE_VIDEO, s.placaDeVideo());
        m = incluir(m, TipoPeca.ARMAZENAMENTO, s.armazenamento());
        m = incluir(m, TipoPeca.FONTE, s.fonte());
        m = incluir(m, TipoPeca.GABINETE, s.gabinete());
        return incluir(m, TipoPeca.VENTOINHA, s.ventoinha());
    }

    private Montagem incluir(Montagem montagem, TipoPeca esperado, String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return montagem;
        }
        Peca peca = catalogo.buscar(codigo);
        if (peca.getTipo() != esperado) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT,
                    "A peça \"" + codigo + "\" foi enviada no lugar errado da montagem.");
        }
        return montagem.com(peca);
    }
}

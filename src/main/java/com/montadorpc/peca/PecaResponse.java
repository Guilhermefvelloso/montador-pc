package com.montadorpc.peca;

import java.math.BigDecimal;
import java.util.List;

public record PecaResponse(
        String codigo,
        TipoPeca tipo,
        String nome,
        String marca,
        BigDecimal preco,
        List<Especificacao> especificacoes) {

    public static PecaResponse de(Peca peca) {
        return new PecaResponse(peca.getCodigo(), peca.getTipo(), peca.getNome(), peca.getMarca(),
                peca.getPreco(), peca.especificacoes());
    }
}

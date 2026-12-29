package com.montadorpc.montagem;

import java.util.List;

import com.montadorpc.peca.PecaResponse;

/** Uma peça do catálogo e o que aconteceria se ela entrasse na montagem atual. */
public record OpcaoResponse(PecaResponse peca, Situacao situacao, List<Problema> problemas) {
}

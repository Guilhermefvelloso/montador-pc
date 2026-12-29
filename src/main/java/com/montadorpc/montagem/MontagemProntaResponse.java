package com.montadorpc.montagem;

/** Uma montagem da página inicial, conferida com o catálogo e os preços de hoje. */
public record MontagemProntaResponse(String nome, String para, MontagemResponse montagem) {
}

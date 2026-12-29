package com.montadorpc.montagem;

import java.util.List;

import com.montadorpc.peca.TipoPeca;

/** Algo que não combina na montagem, com as peças envolvidas. */
public record Problema(Nivel nivel, String titulo, String mensagem, List<TipoPeca> pecas) {

    public enum Nivel {
        /** O PC não funciona assim. */
        ERRO,
        /** Funciona, mas pede atenção. */
        AVISO
    }

    public static Problema erro(String titulo, String mensagem, TipoPeca... pecas) {
        return new Problema(Nivel.ERRO, titulo, mensagem, List.of(pecas));
    }

    public static Problema aviso(String titulo, String mensagem, TipoPeca... pecas) {
        return new Problema(Nivel.AVISO, titulo, mensagem, List.of(pecas));
    }
}

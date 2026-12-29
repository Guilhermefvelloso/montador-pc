package com.montadorpc.montagem;

import java.util.List;

public enum Situacao {
    COMPATIVEL, COM_AVISOS, INCOMPATIVEL;

    static Situacao de(List<Problema> problemas) {
        if (problemas.isEmpty()) {
            return COMPATIVEL;
        }
        return problemas.stream().anyMatch(p -> p.nivel() == Problema.Nivel.ERRO)
                ? INCOMPATIVEL : COM_AVISOS;
    }
}

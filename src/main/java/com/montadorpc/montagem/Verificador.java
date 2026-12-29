package com.montadorpc.montagem;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;

/** Passa a montagem por todas as regras cadastradas. */
@Component
public class Verificador {

    private final List<RegraDeCompatibilidade> regras;

    public Verificador(List<RegraDeCompatibilidade> regras) {
        this.regras = regras;
    }

    public List<Problema> verificar(Montagem montagem) {
        return regras.stream()
                .map(regra -> regra.verificar(montagem))
                .flatMap(Optional::stream)
                .toList();
    }
}

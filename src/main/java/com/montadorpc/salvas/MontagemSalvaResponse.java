package com.montadorpc.salvas;

import java.time.Instant;
import java.util.List;

import com.montadorpc.montagem.MontagemResponse;
import com.montadorpc.montagem.MontagemService.ForaDoCatalogo;
import com.montadorpc.montagem.MontagemService.MontagemGuardada;

/** A montagem conferida com o catálogo de hoje: o total usa o preço atual. */
public record MontagemSalvaResponse(
        Long id,
        String nome,
        Instant atualizadaEm,
        MontagemResponse montagem,
        List<ForaDoCatalogo> foraDoCatalogo) {

    static MontagemSalvaResponse de(MontagemSalva salva, MontagemGuardada guardada) {
        return new MontagemSalvaResponse(salva.getId(), salva.getNome(), salva.getAtualizadaEm(),
                guardada.montagem(), guardada.foraDoCatalogo());
    }
}

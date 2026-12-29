package com.montadorpc.sugestao;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.montadorpc.montagem.Montagem;
import com.montadorpc.montagem.Problema;
import com.montadorpc.peca.Peca;
import com.montadorpc.peca.TipoPeca;

/** O que a montagem precisa ter. É imutável: cada melhoria devolve outro pedido. */
record Pedido(Map<Exigencia, Integer> minimos, Map<TipoPeca, Opcao> decididas, boolean aceitaAvisos) {

    /** Vale para qualquer uso: 16 GB em dois pentes, para a memória trabalhar em canal duplo, e ar circulando. */
    static final Pedido BASICO = new Pedido(
            Map.of(Exigencia.MEMORIA_GB, 16, Exigencia.PENTES, 2, Exigencia.VENTOINHAS, 1), Map.of(), false);

    Pedido exigindo(Exigencia exigencia, int minimo) {
        Map<Exigencia, Integer> novos = new EnumMap<>(minimos);
        novos.put(exigencia, minimo);
        return new Pedido(novos, decididas, aceitaAvisos);
    }

    Pedido com(Peca peca) {
        return decidindo(peca.getTipo(), new Opcao(peca, 1));
    }

    Pedido sem(TipoPeca tipo) {
        return decidindo(tipo, Opcao.NENHUMA);
    }

    Pedido aceitandoAvisos() {
        return new Pedido(minimos, decididas, true);
    }

    /** Confere a última peça escolhida. O que depende das próximas é conferido quando elas chegarem. */
    boolean aceita(Montagem montagem, TipoPeca ultima, List<Problema> problemas) {
        return !montagem.faltando().contains(ultima)
                && problemas.stream().allMatch(p -> aceitaAvisos && p.nivel() == Problema.Nivel.AVISO)
                && minimos.entrySet().stream().filter(m -> m.getKey().peca() == ultima)
                        .allMatch(m -> m.getKey().medir(montagem) >= m.getValue());
    }

    private Pedido decidindo(TipoPeca tipo, Opcao opcao) {
        Map<TipoPeca, Opcao> novas = new EnumMap<>(TipoPeca.class);
        novas.putAll(decididas);
        novas.put(tipo, opcao);
        return new Pedido(minimos, novas, aceitaAvisos);
    }
}

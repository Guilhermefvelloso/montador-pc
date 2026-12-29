package com.montadorpc.montagem.regras;

import java.util.List;

import com.montadorpc.montagem.RegraDeCompatibilidade;

/** Dá aos testes acesso às regras, que são visíveis só dentro deste pacote. */
public final class TodasAsRegras {

    private TodasAsRegras() {
    }

    public static List<RegraDeCompatibilidade> lista() {
        return List.of(new SoqueteRegra(), new BiosRegra(), new TipoDeMemoriaRegra(),
                new SlotsDeMemoriaRegra(), new CapacidadeDeMemoriaRegra(), new PotenciaDaFonteRegra(),
                new VelocidadeDoSsdRegra(), new TamanhoDaPlacaMaeRegra(), new ComprimentoDoVideoRegra(),
                new VentilacaoRegra(), new LugarParaVentoinhasRegra());
    }
}

package com.montadorpc.montagem;

import java.util.EnumMap;
import java.util.Map;

import com.montadorpc.peca.TipoPeca;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** Códigos das peças escolhidas; o que não veio ainda não foi escolhido. */
@Embeddable
public record Selecao(
        String processador,
        String placaMae,
        String memoria,
        @Min(value = 1, message = "Escolha pelo menos 1 kit de memória.")
        @Max(value = Selecao.MAXIMO_DE_KITS, message = "Escolha no máximo 4 kits de memória.")
        Integer kits,
        String placaDeVideo,
        String armazenamento,
        String fonte,
        String gabinete,
        String ventoinha) {

    public static final int MAXIMO_DE_KITS = 4;

    public Selecao {
        kits = kits == null ? 1 : kits;
    }

    /** Só os tipos escolhidos, na ordem da montagem. */
    public Map<TipoPeca, String> codigos() {
        Map<TipoPeca, String> codigos = new EnumMap<>(TipoPeca.class);
        codigos.put(TipoPeca.PROCESSADOR, processador);
        codigos.put(TipoPeca.PLACA_MAE, placaMae);
        codigos.put(TipoPeca.MEMORIA, memoria);
        codigos.put(TipoPeca.PLACA_DE_VIDEO, placaDeVideo);
        codigos.put(TipoPeca.ARMAZENAMENTO, armazenamento);
        codigos.put(TipoPeca.FONTE, fonte);
        codigos.put(TipoPeca.GABINETE, gabinete);
        codigos.put(TipoPeca.VENTOINHA, ventoinha);
        codigos.values().removeIf(codigo -> codigo == null || codigo.isBlank());
        return codigos;
    }
}

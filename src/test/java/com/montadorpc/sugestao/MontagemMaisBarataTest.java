package com.montadorpc.sugestao;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.montadorpc.montagem.Montagem;
import com.montadorpc.montagem.Verificador;
import com.montadorpc.montagem.regras.TodasAsRegras;
import com.montadorpc.peca.Armazenamento;
import com.montadorpc.peca.Fonte;
import com.montadorpc.peca.Gabinete;
import com.montadorpc.peca.Memoria;
import com.montadorpc.peca.Peca;
import com.montadorpc.peca.PlacaDeVideo;
import com.montadorpc.peca.PlacaMae;
import com.montadorpc.peca.Processador;
import com.montadorpc.peca.TipoPeca;
import com.montadorpc.peca.Ventoinha;
import org.junit.jupiter.api.Test;

/** A busca sozinha, com um catálogo pequeno em que dá para fazer a conta de cabeça. */
class MontagemMaisBarataTest {

    private static final Processador CPU = new Processador("cpu", "CPU", "X", reais(500), "AM4", 6, 12, true, 88, "B450", 19000);
    private static final PlacaMae B450 = new PlacaMae("b450", "B450", "X", reais(300), "AM4", "B450", "DDR4", 4, 64, "ATX", 3);
    private static final PlacaMae B550 = new PlacaMae("b550", "B550", "X", reais(400), "AM4", "B550", "DDR4", 4, 64, "ATX", 4);
    private static final PlacaMae INTEL = new PlacaMae("intel", "Intel", "X", reais(100), "LGA1700", "H610", "DDR4", 2, 64, "ATX", 3);
    private static final Memoria MEMORIA = new Memoria("ram", "RAM", "X", reais(150), "DDR4", 1, 8, 3200);
    private static final Armazenamento SSD = new Armazenamento("ssd", "SSD", "X", reais(200), "NVMe", 3, 1000, 3500);
    private static final Fonte FONTE = new Fonte("fonte", "Fonte", "X", reais(250), 500, "80 Plus Bronze");
    private static final Gabinete FECHADO = new Gabinete("fechado", "Fechado", "X", reais(100), "ATX", 300, 0, 6);
    private static final Gabinete VENTILADO = new Gabinete("ventilado", "Ventilado", "X", reais(350), "ATX", 300, 2, 6);
    private static final Ventoinha KIT = new Ventoinha("kit", "Kit", "X", reais(120), 3, 120, false);

    @Test
    void escolheAMaisBarataQueCombinaESemAviso() {
        Montagem montagem = procurar(Pedido.BASICO, 5000, CPU, INTEL, B450, B550, MEMORIA, SSD, FONTE, VENTILADO);

        // a placa Intel não encaixa e a B450 pede atenção com a BIOS
        assertThat(montagem.placaMae()).isEqualTo(B550);
        assertThat(montagem.kitsDeMemoria()).isEqualTo(2);
        assertThat(montagem.total()).isEqualByComparingTo("2000");
    }

    @Test
    void soAceitaAvisoQuandoOPedidoDeixa() {
        assertThat(procurar(Pedido.BASICO.aceitandoAvisos(), 1950, CPU, B450, B550, MEMORIA, SSD, FONTE, VENTILADO)
                .placaMae()).isEqualTo(B450);
        assertThat(procurar(Pedido.BASICO, 1950, CPU, B450, B550, MEMORIA, SSD, FONTE, VENTILADO)).isNull();
    }

    @Test
    void gabineteSemVentoinhaVemComUmKit() {
        Montagem montagem = procurar(Pedido.BASICO, 5000, CPU, B550, MEMORIA, SSD, FONTE, FECHADO, VENTILADO, KIT);

        assertThat(montagem.gabinete()).isEqualTo(FECHADO);
        assertThat(montagem.ventoinha()).isEqualTo(KIT);
        assertThat(procurar(Pedido.BASICO, 5000, CPU, B550, MEMORIA, SSD, FONTE, FECHADO)).isNull();
    }

    @Test
    void oLimiteContaAteOUltimoCentavo() {
        Peca[] catalogo = {CPU, B550, MEMORIA, SSD, FONTE, VENTILADO};

        assertThat(procurar(Pedido.BASICO, 2000, catalogo)).isNotNull();
        assertThat(procurar(Pedido.BASICO, 1999, catalogo)).isNull();
    }

    @Test
    void cumpreOQueOPedidoExigeEOQueJaFoiDecidido() {
        PlacaDeVideo video = new PlacaDeVideo("gpu", "GPU", "X", reais(900), 8, 160, 240, 500, 15000);
        Peca[] catalogo = {CPU, B550, MEMORIA, SSD, FONTE, VENTILADO, video};

        assertThat(procurar(Pedido.BASICO, 9000, catalogo).placaDeVideo()).isNull();
        assertThat(procurar(Pedido.BASICO.exigindo(Exigencia.VIDEO_GB, 8), 9000, catalogo).placaDeVideo()).isEqualTo(video);
        assertThat(procurar(Pedido.BASICO.com(video), 9000, catalogo).placaDeVideo()).isEqualTo(video);
        assertThat(procurar(Pedido.BASICO.com(video).sem(TipoPeca.PLACA_DE_VIDEO), 9000, catalogo).placaDeVideo()).isNull();
        assertThat(procurar(Pedido.BASICO.exigindo(Exigencia.MEMORIA_GB, 32), 9000, catalogo).memoriaGb()).isEqualTo(32);
        assertThat(procurar(Pedido.BASICO.exigindo(Exigencia.SSD_GB, 2000), 9000, catalogo)).isNull();
    }

    private static Montagem procurar(Pedido pedido, int limite, Peca... catalogo) {
        List<Peca> pecas = new ArrayList<>(List.of(catalogo));
        pecas.sort(Comparator.comparing(Peca::getPreco));
        return new MontagemMaisBarata(pecas, new Verificador(TodasAsRegras.lista()))
                .procurar(pedido, reais(limite)).orElse(null);
    }

    private static BigDecimal reais(int valor) {
        return BigDecimal.valueOf(valor);
    }
}

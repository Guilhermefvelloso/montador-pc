package com.montadorpc.montagem;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import com.montadorpc.montagem.Problema.Nivel;
import com.montadorpc.montagem.regras.TodasAsRegras;
import com.montadorpc.peca.Armazenamento;
import com.montadorpc.peca.Fonte;
import com.montadorpc.peca.Gabinete;
import com.montadorpc.peca.Memoria;
import com.montadorpc.peca.PlacaDeVideo;
import com.montadorpc.peca.PlacaMae;
import com.montadorpc.peca.Processador;
import com.montadorpc.peca.TipoPeca;
import com.montadorpc.peca.Ventoinha;
import org.junit.jupiter.api.Test;

/** Regras testadas sozinhas, sem Spring nem banco. */
class RegrasTest {

    private static final BigDecimal CEM = new BigDecimal("100.00");

    private final Verificador verificador = new Verificador(TodasAsRegras.lista());

    @Test
    void montagemQueCombinaNaoTemProblema() {
        Montagem m = completa();

        assertThat(verificador.verificar(m)).isEmpty();
        assertThat(m.faltando()).isEmpty();
    }

    @Test
    void montagemVaziaNaoTemProblemaSoPecasFaltando() {
        assertThat(verificador.verificar(Montagem.vazia())).isEmpty();
        assertThat(Montagem.vazia().faltando()).doesNotContain(TipoPeca.VENTOINHA).hasSize(TipoPeca.values().length - 1);
    }

    @Test
    void soqueteDiferenteEhErro() {
        assertUnico(completa().com(cpu("AM5", 76, false, null)), Nivel.ERRO, "O processador não encaixa");
    }

    @Test
    void chipsetAntigoPedeAtencaoComBios() {
        assertUnico(completa().com(cpu("AM4", 76, false, "A520,B450")), Nivel.AVISO,
                "Pode precisar atualizar a BIOS");
    }

    @Test
    void soqueteErradoNaoGeraTambemAvisoDeBios() {
        assertUnico(completa().com(cpu("AM5", 76, false, "B450")), Nivel.ERRO, "O processador não encaixa");
    }

    @Test
    void ddrDiferenteEhErro() {
        assertUnico(completa().com(memoria("DDR5", 2, 8)), Nivel.ERRO, "A memória não encaixa");
    }

    @Test
    void ocuparTodosOsSlotsPodeMasPassarNao() {
        assertThat(verificador.verificar(completa().comKitsDeMemoria(2))).isEmpty();
        assertUnico(completa().comKitsDeMemoria(3), Nivel.ERRO, "Faltam slots de memória");
    }

    @Test
    void memoriaAcimaDoLimiteDaPlacaEhErro() {
        assertThat(verificador.verificar(completa().com(memoria("DDR4", 2, 32)))).isEmpty();
        assertUnico(completa().com(memoria("DDR4", 2, 48)), Nivel.ERRO, "Memória acima do limite");
    }

    @Test
    void fonteEhErroAbaixoOuColadaNoConsumoEAvisoSemFolga() {
        // 76 (processador) + 160 (vídeo) + 75 (resto) = 311 W; com folga, 450 W
        assertThat(completa().consumoWatts()).isEqualTo(311);
        assertThat(completa().fonteRecomendadaWatts()).isEqualTo(450);

        assertUnico(completa().com(fonte(310)), Nivel.ERRO, "A fonte é fraca demais");
        // 311 W passam de 90% de uma fonte de 345 W, mas não de uma de 346 W
        assertUnico(completa().com(fonte(345)), Nivel.ERRO, "A fonte é fraca demais");
        assertThat(verificador.verificar(completa().com(fonte(345))).getFirst().mensagem()).contains("quase tudo");
        assertUnico(completa().com(fonte(346)), Nivel.AVISO, "A fonte está no limite");
        assertThat(verificador.verificar(completa().com(fonte(450)))).isEmpty();
    }

    @Test
    void fonteRecomendadaRespeitaOMinimoDaPlacaDeVideo() {
        Montagem m = completa().com(video(500));

        assertThat(m.fonteRecomendadaWatts()).isEqualTo(500);
        assertUnico(m.com(fonte(450)), Nivel.AVISO, "A fonte está no limite");
        assertThat(verificador.verificar(m.com(fonte(450))).getFirst().mensagem()).contains("abaixo do mínimo", "500 W");
        assertThat(verificador.verificar(m.com(fonte(500)))).isEmpty();
    }

    @Test
    void placaDeVideoSoEhOpcionalComVideoIntegrado() {
        Montagem semVideo = new Montagem(cpu("AM4", 88, true, null), placa(), memoria("DDR4", 2, 8), 1,
                null, ssd("SATA", null), fonte(450), gabinete("Micro-ATX", 330), null);
        assertThat(semVideo.faltando()).isEmpty();
        assertThat(semVideo.com(cpu("AM4", 76, false, null)).faltando())
                .containsExactly(TipoPeca.PLACA_DE_VIDEO);
    }

    @Test
    void totalContaCadaKitDeMemoria() {
        assertThat(completa().total()).isEqualByComparingTo("700.00");
        assertThat(completa().comKitsDeMemoria(2).total()).isEqualByComparingTo("800.00");
        assertThat(Montagem.vazia().comKitsDeMemoria(3).total()).isEqualByComparingTo("0");
    }

    @Test
    void ssdMaisNovoQueOSlotSoPerdeVelocidade() {
        assertUnico(completa().com(ssd("NVMe", 4)), Nivel.AVISO, "O SSD vai rodar mais devagar");
        assertThat(verificador.verificar(completa().com(ssd("SATA", null)))).isEmpty();
    }

    @Test
    void placaMaeMaiorQueOGabineteEhErro() {
        assertUnico(completa().com(gabinete("Mini-ITX", 330)), Nivel.ERRO, "A placa-mãe não cabe no gabinete");
        assertThat(verificador.verificar(completa().com(gabinete("ATX,Micro-ATX", 330)))).isEmpty();
    }

    @Test
    void placaDeVideoMaisCompridaQueOGabineteEhErro() {
        assertThat(verificador.verificar(completa().com(gabinete("Micro-ATX", 240)))).isEmpty();
        assertUnico(completa().com(gabinete("Micro-ATX", 239)), Nivel.ERRO,
                "A placa de vídeo não cabe no gabinete");
    }

    @Test
    void ventoinhasQueNaoCabemNoGabineteDaoAviso() {
        assertThat(verificador.verificar(comVentoinhas(2, 4, 2))).isEmpty();
        assertThat(verificador.verificar(completa().com(gabinete(2, 2)))).isEmpty();

        assertUnico(comVentoinhas(2, 4, 3), Nivel.AVISO, "As ventoinhas não cabem todas");
        assertThat(avisoDe(comVentoinhas(2, 4, 3))).isEqualTo("O Gabinete tem lugar para 4 e já vem com 2. Do kit, só cabem 2.");
        assertThat(avisoDe(comVentoinhas(3, 4, 3))).endsWith("Do kit, só cabe 1.");
        assertThat(avisoDe(comVentoinhas(4, 4, 1))).endsWith("Do kit, nenhuma cabe.");
        assertThat(avisoDe(comVentoinhas(0, 2, 3))).isEqualTo("O Gabinete tem lugar para 2. Do kit, só cabem 2.");
    }

    private String avisoDe(Montagem montagem) {
        return verificador.verificar(montagem).getFirst().mensagem();
    }

    private static Montagem comVentoinhas(int doGabinete, int maximo, int doKit) {
        return completa().com(gabinete(doGabinete, maximo))
                .com(new Ventoinha("vent", "Ventoinha", "X", CEM, doKit, 120, false));
    }

    private void assertUnico(Montagem montagem, Nivel nivel, String titulo) {
        List<Problema> problemas = verificador.verificar(montagem);
        assertThat(problemas).hasSize(1);
        assertThat(problemas.getFirst().nivel()).isEqualTo(nivel);
        assertThat(problemas.getFirst().titulo()).isEqualTo(titulo);
    }

    private static Montagem completa() {
        return new Montagem(cpu("AM4", 76, false, null), placa(), memoria("DDR4", 2, 8), 1,
                video(300), ssd("NVMe", 3), fonte(550),
                gabinete("Micro-ATX", 330), null);
    }

    private static PlacaDeVideo video(int fonteMinima) {
        return new PlacaDeVideo("gpu", "GPU", "X", CEM, 6, 160, 240, fonteMinima, 14000);
    }

    private static Processador cpu(String soquete, int watts, boolean video, String bios) {
        return new Processador("cpu", "CPU", "X", CEM, soquete, 6, 12, video, watts, bios, 19000);
    }

    private static PlacaMae placa() {
        return new PlacaMae("placa", "Placa", "X", CEM, "AM4", "B450", "DDR4", 4, 64,
                "Micro-ATX", 3);
    }

    private static Memoria memoria(String tipo, int pentes, int gb) {
        return new Memoria("ram", "RAM", "X", CEM, tipo, pentes, gb, 3200);
    }

    private static Armazenamento ssd(String conexao, Integer pcie) {
        return new Armazenamento("ssd", "SSD", "X", CEM, conexao, pcie, 1000, 3500);
    }

    private static Gabinete gabinete(String formatos, int videoMaximo) {
        return new Gabinete("gab", "Gabinete", "X", CEM, formatos, videoMaximo, 2, 6);
    }

    private static Gabinete gabinete(int ventoinhas, int ventoinhasMaximo) {
        return new Gabinete("gab", "Gabinete", "X", CEM, "Micro-ATX", 330, ventoinhas, ventoinhasMaximo);
    }

    private static Fonte fonte(int watts) {
        return new Fonte("fonte", "Fonte", "X", CEM, watts, "80 Plus");
    }
}

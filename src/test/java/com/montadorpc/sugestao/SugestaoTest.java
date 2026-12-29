package com.montadorpc.sugestao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

import com.montadorpc.montagem.MontagemResponse;
import com.montadorpc.montagem.Situacao;
import com.montadorpc.peca.PecaResponse;
import com.montadorpc.peca.TipoPeca;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** A sugestão com o catálogo de verdade: se uma peça ou regra mudar, estas promessas continuam valendo. */
@SpringBootTest
@AutoConfigureMockMvc
class SugestaoTest {

    private static final BigDecimal UM_CENTAVO = new BigDecimal("0.01");

    @Autowired
    private SugestaoService service;

    @Autowired
    private MockMvc mvc;

    @ParameterizedTest
    @EnumSource(Uso.class)
    void orcamentoInsuficienteDizOValorMinimo(Uso uso) {
        SugestaoResponse sugestao = service.sugerir(uso, new BigDecimal("1500"));

        assertThat(sugestao.montagem()).isNull();
        assertThat(sugestao.sobra()).isNull();
        assertThat(sugestao.valorMinimo()).isGreaterThan(new BigDecimal("1500"));
    }

    @ParameterizedTest
    @EnumSource(Uso.class)
    void oValorMinimoCompraUmPcEUmCentavoAMenosNao(Uso uso) {
        BigDecimal minimo = service.sugerir(uso, BigDecimal.ONE).valorMinimo();

        SugestaoResponse noMinimo = service.sugerir(uso, minimo);
        assertCumpreAsPromessas(noMinimo);
        assertThat(noMinimo.sobra()).isEqualByComparingTo("0");
        assertThat(service.sugerir(uso, minimo.subtract(UM_CENTAVO)).montagem()).isNull();
    }

    @ParameterizedTest(name = "{0} com R$ {1}")
    @CsvSource({
            "JOGOS_LEVES, 3200", "JOGOS_LEVES, 5000", "JOGOS_LEVES, 12000",
            "JOGOS_PESADOS, 4500", "JOGOS_PESADOS, 7000", "JOGOS_PESADOS, 15000",
            "ESTUDO_E_TRABALHO, 3000", "ESTUDO_E_TRABALHO, 4500", "ESTUDO_E_TRABALHO, 8000"})
    void orcamentoBaixoMedioEAltoDaoUmPcCompletoESemAviso(Uso uso, BigDecimal orcamento) {
        SugestaoResponse sugestao = assertTimeout(Duration.ofSeconds(1), () -> service.sugerir(uso, orcamento));

        assertCumpreAsPromessas(sugestao);
        assertThat(sugestao.montagem().situacao()).isEqualTo(Situacao.COMPATIVEL);
        PecaResponse processador = peca(sugestao, TipoPeca.PROCESSADOR);
        assertThat(sugestao.motivo()).contains(processador.nome());
    }

    @ParameterizedTest
    @EnumSource(Uso.class)
    void cumpreAsPromessasEmQualquerOrcamento(Uso uso) {
        int minimo = service.sugerir(uso, BigDecimal.ONE).valorMinimo().intValue() + 1;
        for (int orcamento = minimo; orcamento <= 18000; orcamento += 450) {
            assertCumpreAsPromessas(service.sugerir(uso, BigDecimal.valueOf(orcamento)));
        }
    }

    @Test
    void jogoPesadoTemPlacaDeVideoEEstudoNao() {
        assertThat(peca(service.sugerir(Uso.JOGOS_PESADOS, new BigDecimal("4500")), TipoPeca.PLACA_DE_VIDEO)).isNotNull();
        assertThat(peca(service.sugerir(Uso.ESTUDO_E_TRABALHO, new BigDecimal("15000")), TipoPeca.PLACA_DE_VIDEO)).isNull();
    }

    @Test
    void avisaQuandoMaisDinheiroNaoMudariaNada() {
        assertThat(service.sugerir(Uso.JOGOS_PESADOS, new BigDecimal("5000")).noMaximo()).isFalse();

        SugestaoResponse folgada = service.sugerir(Uso.JOGOS_PESADOS, new BigDecimal("90000"));
        assertThat(folgada.noMaximo()).isTrue();
        assertThat(service.sugerir(Uso.JOGOS_PESADOS, new BigDecimal("100000")).montagem()).isEqualTo(folgada.montagem());
    }

    @Test
    void aApiSugereSemLogin() throws Exception {
        mvc.perform(get("/api/montagem/sugestao?orcamento=5000&uso=JOGOS_PESADOS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.montagem.completa").value(true))
                .andExpect(jsonPath("$.montagem.problemas").isEmpty())
                .andExpect(jsonPath("$.motivo").isNotEmpty());
        mvc.perform(get("/api/montagem/sugestao?orcamento=800&uso=JOGOS_LEVES"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.montagem").isEmpty())
                .andExpect(jsonPath("$.valorMinimo").isNumber());
    }

    @Test
    void pedidoErradoExplicaCadaCampo() throws Exception {
        mvc.perform(get("/api/montagem/sugestao"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.orcamento").value("Diga quanto você quer gastar."))
                .andExpect(jsonPath("$.campos.uso").value("Escolha para que você vai usar o PC."));
        mvc.perform(get("/api/montagem/sugestao?orcamento=0&uso=JOGOS_LEVES"))
                .andExpect(jsonPath("$.campos.orcamento").value("O orçamento precisa ser de pelo menos R$ 1."));
        mvc.perform(get("/api/montagem/sugestao?orcamento=100001&uso=JOGOS_LEVES"))
                .andExpect(jsonPath("$.campos.orcamento").value("O orçamento pode ir até R$ 100.000."));
        mvc.perform(get("/api/montagem/sugestao?orcamento=muito&uso=TUDO"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.orcamento").value("O valor de \"orcamento\" não é válido."))
                .andExpect(jsonPath("$.campos.uso").value("O valor de \"uso\" não é válido."));
    }

    /** O que nenhuma sugestão pode deixar de cumprir, com qualquer orçamento. */
    private static void assertCumpreAsPromessas(SugestaoResponse sugestao) {
        MontagemResponse montagem = sugestao.montagem();
        assertThat(montagem).as("montagem para %s", sugestao).isNotNull();
        assertThat(montagem.completa()).isTrue();
        assertThat(montagem.situacao()).isNotEqualTo(Situacao.INCOMPATIVEL);
        assertThat(montagem.total()).isLessThanOrEqualTo(sugestao.orcamento());
        assertThat(sugestao.sobra()).isEqualByComparingTo(sugestao.orcamento().subtract(montagem.total()));
        assertThat(sugestao.motivo()).isNotBlank();
        assertThat(temVentilacao(sugestao)).isTrue();
    }

    private static boolean temVentilacao(SugestaoResponse sugestao) {
        return peca(sugestao, TipoPeca.VENTOINHA) != null || peca(sugestao, TipoPeca.GABINETE).especificacoes().stream()
                .anyMatch(e -> e.nome().equals("Ventoinhas") && !e.valor().startsWith("0"));
    }

    private static PecaResponse peca(SugestaoResponse sugestao, TipoPeca tipo) {
        List<PecaResponse> pecas = sugestao.montagem().pecas();
        return pecas.stream().filter(p -> p.tipo() == tipo).findFirst().orElse(null);
    }
}

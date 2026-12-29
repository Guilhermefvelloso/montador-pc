package com.montadorpc;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** A API de ponta a ponta, com o banco e o catálogo inicial. */
@SpringBootTest
@AutoConfigureMockMvc
class ApiTest {

    private static final String AM4 = "processador=ryzen-7-5700x&placaMae=gigabyte-b550-ud-ac"
            + "&memoria=hyperx-fury-rgb-ddr4-32gb&placaDeVideo=gigabyte-rtx-2060"
            + "&fonte=cooler-master-mpe-gold-650"
            + "&armazenamento=kingston-a400-120gb&gabinete=fractal-focus-g";

    @Autowired
    private MockMvc mvc;

    @Test
    void listaTodasAsPecasOuSoUmTipo() throws Exception {
        mvc.perform(get("/api/pecas")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(53)));
        mvc.perform(get("/api/pecas?tipo=FONTE"))
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].codigo").value("corsair-vs650"));
    }

    @Test
    void montagemCompativel() throws Exception {
        mvc.perform(get("/api/montagem?" + AM4))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.situacao").value("COMPATIVEL"))
                .andExpect(jsonPath("$.completa").value(true))
                .andExpect(jsonPath("$.consumoWatts").value(311))
                .andExpect(jsonPath("$.total").value(4579.30));
    }

    @Test
    void am5NaPlacaAm4EhIncompativel() throws Exception {
        mvc.perform(get("/api/montagem?processador=ryzen-5-7600&placaMae=asus-tuf-b450-plus"))
                .andExpect(jsonPath("$.situacao").value("INCOMPATIVEL"))
                .andExpect(jsonPath("$.completa").value(false))
                .andExpect(jsonPath("$.problemas[0].mensagem")
                        .value("O processador usa soquete AM5 e a placa-mãe é AM4."))
                .andExpect(jsonPath("$.problemas[0].pecas", contains("PROCESSADOR", "PLACA_MAE")));
    }

    @Test
    void opcoesDizemQuaisPecasServem() throws Exception {
        mvc.perform(get("/api/montagem/opcoes/PLACA_MAE?processador=ryzen-5-7600"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(9)))
                .andExpect(jsonPath("$[?(@.situacao == 'COMPATIVEL')].peca.codigo",
                        contains("gigabyte-b650m-ds3h", "asus-tuf-b650-plus")));
    }

    @Test
    void opcoesNaoCulpamAPecaPorProblemaDeOutras() throws Exception {
        // processador e placa-mãe não combinam, mas isso não é culpa da fonte
        mvc.perform(get("/api/montagem/opcoes/FONTE?processador=ryzen-5-7600&placaMae=gigabyte-b550-ud-ac"))
                .andExpect(jsonPath("$[?(@.situacao == 'INCOMPATIVEL')]", hasSize(0)))
                .andExpect(jsonPath("$[*].situacao", hasItem("COMPATIVEL")));
    }

    @Test
    void placaAtxNaoCabeEmGabineteMicroAtx() throws Exception {
        mvc.perform(get("/api/montagem/opcoes/GABINETE?placaMae=gigabyte-b550-ud-ac"))
                .andExpect(jsonPath("$[?(@.situacao == 'COMPATIVEL')].peca.codigo",
                        contains("fractal-focus-g", "kolink-observatory-rgb", "corsair-780t")))
                .andExpect(jsonPath("$[?(@.peca.codigo == 'cooler-master-q300l')].situacao",
                        contains("INCOMPATIVEL")));
    }

    @Test
    void gabineteSemVentoinhaPedeUmKit() throws Exception {
        mvc.perform(get("/api/montagem?gabinete=lian-li-o11-dynamic"))
                .andExpect(jsonPath("$.situacao").value("COM_AVISOS"))
                .andExpect(jsonPath("$.problemas[0].titulo").value("Faltam as ventoinhas"));
        mvc.perform(get("/api/montagem?gabinete=lian-li-o11-dynamic&ventoinha=corsair-ll120-rgb"))
                .andExpect(jsonPath("$.situacao").value("COMPATIVEL"))
                .andExpect(jsonPath("$.total").value(1699.80));
        mvc.perform(get("/api/montagem?gabinete=fractal-focus-g"))
                .andExpect(jsonPath("$.situacao").value("COMPATIVEL"));
    }

    @Test
    void errosExplicamOQueHouve() throws Exception {
        mvc.perform(get("/api/montagem?processador=nao-existe"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail", containsString("nao-existe")));
        mvc.perform(get("/api/montagem?processador=corsair-vs650"))
                .andExpect(status().isUnprocessableContent());
        mvc.perform(get("/api/montagem?kits=9")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/montagem/opcoes/IMPRESSORA")).andExpect(status().isBadRequest());
    }
}

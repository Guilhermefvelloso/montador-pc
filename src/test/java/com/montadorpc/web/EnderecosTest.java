package com.montadorpc.web;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Abrir ou recarregar qualquer tela funciona, e isso não esconde os 404 da API. */
@SpringBootTest
@AutoConfigureMockMvc
class EnderecosTest {

    /** O que o navegador manda quando a pessoa abre um endereço. */
    private static final String NAVEGADOR = "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8";

    @Autowired
    private MockMvc mvc;

    @ParameterizedTest
    @ValueSource(strings = {"/montador", "/montador?processador=ryzen-5-7600", "/montador/placa-de-video",
            "/montador/placa-de-video/gigabyte-rtx-2060", "/por-orcamento?orcamento=5000&uso=jogos-pesados",
            "/entrar", "/criar-conta", "/minhas-montagens", "/configuracoes", "/creditos"})
    void telaAbreDiretoPeloEndereco(String endereco) throws Exception {
        mvc.perform(get(endereco).header("Accept", NAVEGADOR))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("/index.html"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/nao-existe", "/montador/a/b/c", "/minhas-montagens/7"})
    void enderecoErradoMostraATelaCom404(String endereco) throws Exception {
        mvc.perform(get(endereco).header("Accept", NAVEGADOR))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("<title>")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/nao-existe", "/api/pecas/nao-existe", "/api/montagem/nao-existe"})
    void erro404DaApiContinuaSendoDaApiAteNoNavegador(String endereco) throws Exception {
        mvc.perform(get(endereco).header("Accept", NAVEGADOR))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Não encontrado"));
    }

    @Test
    void arquivoQueNaoExisteNaoViraATela() throws Exception {
        mvc.perform(get("/assets/nao-existe.js").header("Accept", "*/*"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("O endereço \"/assets/nao-existe.js\" não existe."));
    }
}

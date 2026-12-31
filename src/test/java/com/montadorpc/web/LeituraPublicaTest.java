package com.montadorpc.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** O que a CDN pode guardar e o que nunca pode. */
@SpringBootTest
@AutoConfigureMockMvc
class LeituraPublicaTest {

    @Autowired
    private MockMvc mvc;

    @ParameterizedTest
    @CsvSource({
            "/, 'max-age=0, must-revalidate'",
            "/montador, 'max-age=0, must-revalidate'",
            "/montador/fonte/corsair-vs650, 'max-age=0, must-revalidate'",
            "/minhas-montagens, 'max-age=0, must-revalidate'",
            "/api/pecas, 'max-age=0, must-revalidate'",
            "/api/montagem?processador=ryzen-5-7600, 'max-age=0, must-revalidate'",
            "/api/montagem/prontas, 'max-age=0, must-revalidate'",
            "/pecas/teste.webp, 'max-age=86400'",
            "/assets/teste-abc123.js, 'max-age=31536000'"})
    void oQueEhIgualParaTodosPodeSerGuardadoESaiSemCookie(String endereco, String noNavegador) throws Exception {
        mvc.perform(get(endereco))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", containsString(noNavegador)))
                .andExpect(header().string("Cache-Control", containsString("public")))
                .andExpect(header().string("CDN-Cache-Control", startsWith("max-age=600")))
                .andExpect(header().doesNotExist("Set-Cookie"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/", "/montador", "/api/pecas", "/pecas/teste.webp"})
    void perguntarPeloEnderecoSemLerTambemNaoDaCookie(String endereco) throws Exception {
        mvc.perform(head(endereco)).andExpect(status().isOk()).andExpect(header().doesNotExist("Set-Cookie"));
        mvc.perform(options(endereco)).andExpect(status().isOk()).andExpect(header().doesNotExist("Set-Cookie"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/api/sessao", "/api/montagens", "/api/montagens/1", "/api/saude", "/api/nao-existe",
            "/api/pecas/nao-existe", "/api/montagem?kits=9", "/assets/nao-existe.js", "/nao-existe"})
    void oQueEhDeCadaPessoaEOsErrosNaoSaoGuardados(String endereco) throws Exception {
        String regra = mvc.perform(get(endereco).header("Accept", "text/html,*/*"))
                .andExpect(header().string("Cache-Control", containsString("no-store")))
                .andReturn().getResponse().getHeader("CDN-Cache-Control");
        assertThat(regra).isIn(null, "no-store");
    }

    /** Na Vercel, a data dos arquivos é a mesma em toda publicação: por ela, o navegador acharia que nada mudou. */
    @ParameterizedTest
    @ValueSource(strings = {"/", "/montador", "/criar-conta", "/pecas/teste.webp"})
    void quemJaVisitouRecebeATelaNova(String endereco) throws Exception {
        mvc.perform(get(endereco).header("If-Modified-Since", "Fri, 01 Jan 2100 00:00:00 GMT"))
                .andExpect(status().isOk())
                .andExpect(header().doesNotExist("Last-Modified"));
    }
}

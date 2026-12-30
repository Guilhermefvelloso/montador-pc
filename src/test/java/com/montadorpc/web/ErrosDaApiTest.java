package com.montadorpc.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.net.SocketException;

import org.apache.catalina.connector.ClientAbortException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@ExtendWith(OutputCaptureExtension.class)
class ErrosDaApiTest {

    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new Quebrado())
            .setControllerAdvice(new ErrosDaApi(new ByteArrayResource(new byte[0]))).build();

    @Test
    void trocarDePaginaNoMeioDaRespostaNaoEErro(CapturedOutput registro) throws Exception {
        mvc.perform(get("/foto")).andExpect(content().string(""));
        assertThat(registro).doesNotContain("Erro inesperado", "ClientAbortException");
    }

    /** A mensagem é a mesma da pessoa que saiu, mas aqui quem caiu foi o banco. */
    @Test
    void conexaoPerdidaComOBancoContinuaSendoErro(CapturedOutput registro) throws Exception {
        mvc.perform(get("/banco"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.title").value("Erro no servidor"));
        assertThat(registro).contains("Erro inesperado em uri=/banco");
    }

    @RestController
    static class Quebrado {

        @GetMapping("/foto")
        void foto() throws IOException {
            throw new ClientAbortException(new IOException("Broken pipe"));
        }

        @GetMapping("/banco")
        void banco() {
            throw new DataAccessResourceFailureException("sem conexão", new SocketException("Connection reset by peer"));
        }
    }
}

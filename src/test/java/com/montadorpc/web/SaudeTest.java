package com.montadorpc.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@SpringBootTest
@AutoConfigureMockMvc
class SaudeTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void comOBancoNoArResponde200() throws Exception {
        mvc.perform(get("/api/saude"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.site").value("ok"))
                .andExpect(jsonPath("$.banco").value("ok"));
    }

    @Test
    void semOBancoResponde503() throws Exception {
        var desligado = new DriverManagerDataSource("jdbc:h2:mem:nao-existe;IFEXISTS=TRUE");
        MockMvcBuilders.standaloneSetup(new SaudeController(JdbcClient.create(desligado))).build()
                .perform(get("/api/saude"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.site").value("ok"))
                .andExpect(jsonPath("$.banco").value("sem resposta"));
    }
}

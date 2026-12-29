package com.montadorpc.montagem;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** Se o catálogo ou uma regra mudar, as montagens da página inicial precisam continuar valendo. */
@SpringBootTest
@AutoConfigureMockMvc
class MontagensProntasTest {

    @Autowired
    private MontagemService service;

    @Autowired
    private MockMvc mvc;

    @ParameterizedTest
    @EnumSource(MontagemPronta.class)
    void estaCompletaECompativel(MontagemPronta pronta) {
        MontagemResponse montagem = service.verificar(pronta.selecao());

        assertThat(montagem.problemas()).isEmpty();
        assertThat(montagem.situacao()).isEqualTo(Situacao.COMPATIVEL);
        assertThat(montagem.completa()).isTrue();
        assertThat(montagem.pecas()).hasSameSizeAs(pronta.selecao().codigos().values());
    }

    @Test
    void vaoDaMaisBarataParaAMaisCara() {
        List<BigDecimal> totais = service.prontas().stream().map(p -> p.montagem().total()).toList();

        assertThat(totais).hasSize(3).isSorted().doesNotHaveDuplicates();
    }

    @Test
    void aPaginaInicialRecebeAsTres() throws Exception {
        mvc.perform(get("/api/montagem/prontas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nome", contains("Entrada", "Intermediária", "Avançada")))
                .andExpect(jsonPath("$[0].montagem.kitsDeMemoria").value(2))
                .andExpect(jsonPath("$[2].montagem.pecas[0].codigo").value("ryzen-7-7800x3d"));
    }
}

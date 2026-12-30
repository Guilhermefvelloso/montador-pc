package com.montadorpc.conta;

import static com.montadorpc.Navegador.SENHA;
import static com.montadorpc.Navegador.emailNovo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.montadorpc.Navegador;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class LimiteDeEnviosTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void oMesmoEnderecoNaoCriaContasEmMassa() throws Exception {
        Navegador robo = new Navegador(mvc);
        for (int i = 0; i < LimiteDeEnvios.POR_REDE; i++) {
            robo.comConta();
        }
        robo.pedirConta("Robô", emailNovo(), SENHA)
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.detail").value("Muitas tentativas seguidas. Espere 60 minutos e tente de novo."));

        new Navegador(mvc).comConta(); // outro endereço continua podendo
    }

    @Test
    void cadastroInvalidoNaoGastaOLimite() throws Exception {
        Navegador pessoa = new Navegador(mvc);
        for (int i = 0; i <= LimiteDeEnvios.POR_REDE; i++) {
            pessoa.pedirConta("Ana", emailNovo(), "curta").andExpect(status().isBadRequest());
        }
        pessoa.comConta();
    }

    @Test
    void emIpv6ContaARedeENaoCadaEndereco() {
        assertThat(LimiteDeEnvios.rede("2001:db8:1:2::1")).isEqualTo("20010db800010002")
                .isEqualTo(LimiteDeEnvios.rede("2001:db8:1:2:aaaa:bbbb:cccc:dddd"))
                .isNotEqualTo(LimiteDeEnvios.rede("2001:db8:1:3::1"));
        assertThat(LimiteDeEnvios.rede("::ffff:203.0.113.7")).isEqualTo("203.0.113.7");
        assertThat(LimiteDeEnvios.rede("203.0.113.7")).isEqualTo("203.0.113.7");
    }
}

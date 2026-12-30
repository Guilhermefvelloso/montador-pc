package com.montadorpc.conta;

import static com.montadorpc.Navegador.SENHA;
import static com.montadorpc.Navegador.emailNovo;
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
class LimiteDeCadastrosTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void oMesmoEnderecoNaoCriaContasEmMassa() throws Exception {
        Navegador robo = new Navegador(mvc);
        for (int i = 0; i < LimiteDeCadastros.MAXIMO; i++) {
            robo.comConta();
        }
        robo.cadastrar("Robô", emailNovo(), SENHA)
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.detail").value("Muitas tentativas seguidas. Espere 60 minutos e tente de novo."));

        new Navegador(mvc).comConta(); // outro endereço continua podendo
    }

    @Test
    void cadastroInvalidoNaoGastaOLimite() throws Exception {
        Navegador pessoa = new Navegador(mvc);
        for (int i = 0; i <= LimiteDeCadastros.MAXIMO; i++) {
            pessoa.cadastrar("Ana", emailNovo(), "curta").andExpect(status().isBadRequest());
        }
        pessoa.comConta();
    }
}

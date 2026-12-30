package com.montadorpc.conta;

import static com.montadorpc.Navegador.SENHA;
import static com.montadorpc.Navegador.emailNovo;
import static com.montadorpc.conta.CarteiroDeMentira.cartasPara;
import static com.montadorpc.conta.CarteiroDeMentira.codigoPara;
import static com.montadorpc.conta.CarteiroDeMentira.ultimaPara;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.PATCH;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import com.montadorpc.Navegador;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** O que a pessoa muda na própria conta, em /configuracoes. */
@SpringBootTest
@AutoConfigureMockMvc
class ConfiguracoesTest {

    private static final String NOVA = "outra-senha-456";

    private static final List<Map.Entry<HttpMethod, String>> ROTAS = List.of(
            Map.entry(PATCH, "/api/conta"), Map.entry(POST, "/api/conta/email"),
            Map.entry(POST, "/api/conta/email/confirmacao"), Map.entry(PUT, "/api/conta/senha"),
            Map.entry(DELETE, "/api/conta/outras-sessoes"), Map.entry(POST, "/api/conta/exclusao"));

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate banco;

    private Navegador ana;
    private Navegador celular;
    private String email;

    @BeforeEach
    void entrarEmDoisAparelhos() throws Exception {
        banco.update("delete from limites");
        ana = new Navegador(mvc);
        email = ana.comConta();
        celular = new Navegador(mvc);
        celular.entrar(email, SENHA).andExpect(status().isOk());
    }

    @Test
    void semLoginTudoEhNegado() throws Exception {
        Navegador visitante = new Navegador(mvc);
        for (var rota : ROTAS) {
            visitante.pedir(rota.getKey(), rota.getValue(), "{}").andExpect(status().isUnauthorized());
        }
        visitante.pedir(GET, "/api/conta/outras-sessoes", null).andExpect(status().isUnauthorized());
    }

    @Test
    void semTokenCsrfTudoEhNegadoMesmoComLogin() throws Exception {
        for (var rota : ROTAS) {
            mvc.perform(request(rota.getKey(), rota.getValue()).cookie(ana.cookieDaSessao())
                    .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isForbidden());
        }
    }

    @Test
    void trocarONomeValeNosDoisAparelhos() throws Exception {
        ana.patch("/api/conta", "{\"nome\": \"  Ana   Maria \"}").andExpect(status().isOk())
                .andExpect(jsonPath("$.conta.nome").value("Ana Maria"));
        celular.get("/api/sessao").andExpect(jsonPath("$.conta.nome").value("Ana Maria"));
        ana.patch("/api/conta", "{\"nome\": \" \"}").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").value("Informe o seu nome."));
    }

    @Test
    void trocarOEmailPedeASenhaEOCodigoDoEnderecoNovo() throws Exception {
        String novo = emailNovo();
        pedirEmail(ana, novo, "senha-errada").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.campos.senha").value("A senha não confere."));
        pedirEmail(ana, email, SENHA).andExpect(status().isBadRequest());
        assertThat(cartasPara(novo)).isEmpty();

        pedirEmail(ana, novo.toUpperCase(), SENHA).andExpect(status().isAccepted())
                .andExpect(jsonPath("$.conta.email").value(email)) // até o código, nada muda
                .andExpect(jsonPath("$.codigo.para").value("EMAIL"));
        String sessaoAntes = ana.idDaSessao();
        celular.post("/api/conta/email/confirmacao", codigo(novo)).andExpect(status().isNotFound());
        ana.confirmar(codigoPara(novo)).andExpect(status().isNotFound()); // não serve para criar conta

        ana.post("/api/conta/email/confirmacao", codigo(novo)).andExpect(status().isOk())
                .andExpect(jsonPath("$.conta.email").value(novo))
                .andExpect(jsonPath("$.codigo").value(nullValue()));

        assertThat(ana.idDaSessao()).isNotEqualTo(sessaoAntes);
        ana.get("/api/montagens").andExpect(status().isOk());
        celular.get("/api/sessao").andExpect(jsonPath("$.conta").value(nullValue()));
        assertThat(ultimaPara(email).texto()).contains("p***@teste.com").doesNotContain(novo);
        new Navegador(mvc).entrar(email, SENHA).andExpect(status().isUnauthorized());
        new Navegador(mvc).entrar(novo, SENHA).andExpect(jsonPath("$.conta.email").value(novo));
    }

    @Test
    void trocarParaOEmailDeOutraContaNaoRevelaNada() throws Exception {
        String ocupado = new Navegador(mvc).comConta();
        String respostaOcupado = pedirEmail(ana, ocupado, SENHA).andExpect(status().isAccepted())
                .andReturn().getResponse().getContentAsString();
        String respostaLivre = pedirEmail(celular, emailNovo(), SENHA).andExpect(status().isAccepted())
                .andReturn().getResponse().getContentAsString();

        assertThat(respostaOcupado).isEqualTo(respostaLivre);
        assertThat(codigoPara(ocupado)).isNull();
        assertThat(ultimaPara(ocupado).texto()).contains("já tem uma");
        ana.post("/api/conta/email/confirmacao", "{\"codigo\": \"123456\"}").andExpect(status().isUnprocessableContent());
    }

    @Test
    void reenviarDuranteATrocaNaoTiraDaConta() throws Exception {
        String novo = emailNovo();
        pedirEmail(ana, novo, SENHA);
        banco.update("delete from limites");
        ana.post("/api/codigo", null).andExpect(jsonPath("$.conta.email").value(email))
                .andExpect(jsonPath("$.codigo.para").value("EMAIL"));
        assertThat(cartasPara(novo)).hasSize(2);
    }

    @Test
    void trocarASenhaEncerraAsOutrasSessoesEAvisa() throws Exception {
        String sessaoAntes = ana.idDaSessao();
        trocarSenha("senha-errada", NOVA).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.campos.atual").value("A senha não confere."));
        trocarSenha(SENHA, "curta").andExpect(jsonPath("$.campos.senha", containsString("12 caracteres")));
        trocarSenha(SENHA, SENHA).andExpect(jsonPath("$.campos.senha", containsString("já é a sua senha")));
        trocarSenha(SENHA, VazadasDeMentira.VAZADA)
                .andExpect(jsonPath("$.campos.senha", containsString("vazamentos")));
        celular.get("/api/montagens").andExpect(status().isOk());

        trocarSenha(SENHA, NOVA).andExpect(status().isOk()).andExpect(jsonPath("$.conta.email").value(email));

        assertThat(ana.idDaSessao()).isNotEqualTo(sessaoAntes);
        ana.get("/api/montagens").andExpect(status().isOk());
        celular.get("/api/montagens").andExpect(status().isUnauthorized());
        assertThat(ultimaPara(email).assunto()).contains("Sua senha foi trocada");
        new Navegador(mvc).entrar(email, SENHA).andExpect(status().isUnauthorized());
        new Navegador(mvc).entrar(email, NOVA).andExpect(jsonPath("$.conta.email").value(email));
    }

    /** Quem entrou com a senha roubada e começou a trocar o e-mail perde o pedido quando a dona troca a senha. */
    @Test
    void trocarASenhaDerrubaATrocaDeEmailEmAndamento() throws Exception {
        String doLadrao = emailNovo();
        pedirEmail(celular, doLadrao, SENHA);
        trocarSenha(SENHA, NOVA).andExpect(status().isOk());

        celular.post("/api/conta/email/confirmacao", codigo(doLadrao)).andExpect(status().isUnauthorized());
        assertThat(banco.queryForObject("select count(*) from codigos where email = ?", Integer.class, doLadrao))
                .isZero();
    }

    @Test
    void sairDosOutrosAparelhosMantemEste() throws Exception {
        new Navegador(mvc).entrar(email, SENHA);
        ana.get("/api/conta/outras-sessoes").andExpect(jsonPath("$.quantas").value(2));

        ana.delete("/api/conta/outras-sessoes").andExpect(status().isOk()).andExpect(jsonPath("$.quantas").value(2));

        ana.get("/api/montagens").andExpect(status().isOk());
        celular.get("/api/montagens").andExpect(status().isUnauthorized());
        ana.get("/api/conta/outras-sessoes").andExpect(jsonPath("$.quantas").value(0));
    }

    private static ResultActions pedirEmail(Navegador quem, String novo, String senha) throws Exception {
        return quem.post("/api/conta/email", "{\"email\": \"%s\", \"senha\": \"%s\"}".formatted(novo, senha));
    }

    private ResultActions trocarSenha(String atual, String nova) throws Exception {
        return ana.put("/api/conta/senha", "{\"atual\": \"%s\", \"senha\": \"%s\"}".formatted(atual, nova));
    }

    private static String codigo(String deQuem) {
        return "{\"codigo\": \"%s\"}".formatted(codigoPara(deQuem));
    }
}

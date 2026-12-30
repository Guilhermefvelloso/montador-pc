package com.montadorpc.conta;

import static com.montadorpc.Navegador.SENHA;
import static com.montadorpc.Navegador.emailNovo;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import com.montadorpc.Navegador;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/** Cadastro, login, saída e exclusão da conta. */
@SpringBootTest
@AutoConfigureMockMvc
class ContaTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate banco;

    private Navegador navegador;

    @BeforeEach
    void abrirNavegador() {
        navegador = new Navegador(mvc);
    }

    @Test
    void cadastroGuardaEmailEmMinusculasESenhaComBcryptEJaEntra() throws Exception {
        String email = emailNovo();

        navegador.cadastrar("  Ana Lima ", "  " + email.toUpperCase() + " ", SENHA)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.conta.nome").value("Ana Lima"))
                .andExpect(jsonPath("$.conta.email").value(email));

        navegador.get("/api/sessao").andExpect(jsonPath("$.conta.nome").value("Ana Lima"));
        String hash = banco.queryForObject("select senha_hash from usuarios where email = ?", String.class, email);
        assertThat(hash).startsWith("$2a$").doesNotContain(SENHA);
    }

    @Test
    void emailRepetidoNaoPassaNemTrocandoMaiusculas() throws Exception {
        String email = navegador.comConta();

        new Navegador(mvc).cadastrar("Outra", email.toUpperCase(), SENHA)
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Já existe uma conta com esse e-mail."));
    }

    @Test
    void senhaVaiDe8CaracteresAte72Bytes() throws Exception {
        navegador.cadastrar("Ana", emailNovo(), "1234567")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.senha").value("A senha precisa ter pelo menos 8 caracteres."));
        navegador.cadastrar("Ana", emailNovo(), "a".repeat(73))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.senha", containsString("longa demais")));
        // 37 letras, mas 74 bytes: cada "é" ocupa dois
        navegador.cadastrar("Ana", emailNovo(), "é".repeat(37)).andExpect(status().isBadRequest());

        navegador.cadastrar("Ana", emailNovo(), "12345678").andExpect(status().isCreated());
        String email = emailNovo();
        new Navegador(mvc).cadastrar("Ana", email, "é".repeat(36)).andExpect(status().isCreated());
        new Navegador(mvc).entrar(email, "é".repeat(36)).andExpect(status().isOk());
    }

    @Test
    void cadastroDizOQueFaltaEmCadaCampo() throws Exception {
        navegador.post("/api/conta", "{\"nome\": \" \", \"email\": \"ana@gmail\"}")
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Pedido inválido"))
                .andExpect(jsonPath("$.campos.nome").value("Informe o seu nome."))
                .andExpect(jsonPath("$.campos.email", containsString("e-mail válido")))
                .andExpect(jsonPath("$.campos.senha", containsString("8 caracteres")));
    }

    @Test
    void loginAceitaOEmailEscritoDeOutroJeitoETrocaOIdDaSessao() throws Exception {
        String email = navegador.comConta();
        Navegador outro = new Navegador(mvc);
        outro.comConta(); // estava em outra conta
        String idAntes = outro.idDaSessao();

        outro.entrar(" " + email.toUpperCase(), SENHA)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conta.email").value(email));

        assertThat(outro.idDaSessao()).isNotNull().isNotEqualTo(idAntes);
        outro.get("/api/montagens").andExpect(status().isOk());
    }

    @Test
    void loginErradoNaoRevelaSeOEmailExiste() throws Exception {
        String email = navegador.comConta();

        String senhaErrada = new Navegador(mvc).entrar(email, "outra-senha")
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("E-mail ou senha incorretos."))
                .andReturn().getResponse().getContentAsString();
        String semConta = new Navegador(mvc).entrar(emailNovo(), "outra-senha")
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();

        assertThat(semConta).isEqualTo(senhaErrada);
    }

    @Test
    void depoisDeCincoSenhasErradasTravaAteASenhaCerta() throws Exception {
        String email = navegador.comConta();
        Navegador outro = new Navegador(mvc);
        for (int i = 0; i < LimiteDeTentativas.MAXIMO; i++) {
            outro.entrar(email, "errada-" + i).andExpect(status().isUnauthorized());
        }

        outro.entrar(email, SENHA)
                .andExpect(status().isTooManyRequests())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.title").value("Muitas tentativas"))
                .andExpect(jsonPath("$.detail").value("Muitas tentativas seguidas. Espere 10 minutos e tente de novo."));

        // a trava é do e-mail: as outras contas continuam entrando
        String outroEmail = new Navegador(mvc).comConta();
        outro.entrar(outroEmail, SENHA).andExpect(status().isOk());
    }

    @Test
    void acertarASenhaZeraAContagem() throws Exception {
        String email = navegador.comConta();
        Navegador outro = new Navegador(mvc);
        for (int volta = 0; volta < 2; volta++) {
            for (int i = 1; i < LimiteDeTentativas.MAXIMO; i++) {
                outro.entrar(email, "errada-" + i).andExpect(status().isUnauthorized());
            }
            outro.entrar(email, SENHA).andExpect(status().isOk());
        }
    }

    @Test
    void aSessaoVaiParaOBancoSemOHashDaSenha() throws Exception {
        String email = navegador.comConta();

        byte[] guardado = banco.queryForObject("""
                select attribute_bytes from spring_session_attributes where session_primary_id =
                    (select primary_id from spring_session where principal_name = ?)""", byte[].class, email);

        assertThat(new String(guardado, StandardCharsets.ISO_8859_1)).contains(email).doesNotContain("$2a$");
    }

    /** Acontece quando uma atualização do site muda as classes que estavam guardadas. */
    @Test
    void sessaoQueNaoAbreMaisViraVisitanteEmVezDeErro() throws Exception {
        String email = navegador.comConta();
        banco.update("""
                update spring_session_attributes set attribute_bytes = ? where session_primary_id =
                    (select primary_id from spring_session where principal_name = ?)""", new byte[] {1, 2, 3}, email);

        navegador.get("/api/sessao").andExpect(status().isOk()).andExpect(jsonPath("$.conta").value(nullValue()));
        navegador.get("/api/montagens").andExpect(status().isUnauthorized());
        navegador.entrar(email, SENHA).andExpect(status().isOk());
        navegador.get("/api/montagens").andExpect(status().isOk());
    }

    @Test
    void emailCompridoTambemEntra() throws Exception {
        String email = emailNovo().replace("@", "@" + "departamento.".repeat(14)); // mais de 200 letras

        navegador.cadastrar("Ana", email, SENHA).andExpect(status().isCreated());

        navegador.get("/api/sessao").andExpect(jsonPath("$.conta.email").value(email));
    }

    @Test
    void sairEncerraASessao() throws Exception {
        String email = navegador.comConta();

        navegador.delete("/api/sessao").andExpect(status().isNoContent());

        assertThat(sessoesDe(email)).isZero();
        navegador.get("/api/sessao").andExpect(status().isOk()).andExpect(jsonPath("$.conta").value(nullValue()));
        navegador.get("/api/montagens").andExpect(status().isUnauthorized());
    }

    @Test
    void semTokenCsrfOPedidoEhRecusado() throws Exception {
        for (String caminho : new String[] {"/api/conta", "/api/sessao", "/api/montagens", "/api/conta/exclusao"}) {
            mvc.perform(post(caminho).contentType(MediaType.APPLICATION_JSON).content("{}"))
                    .andExpect(status().isForbidden())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.title").value("Pedido recusado"))
                    .andExpect(jsonPath("$.detail", containsString("Recarregue a página")));
        }
        mvc.perform(delete("/api/sessao")).andExpect(status().isForbidden());
    }

    @Test
    void apagarAContaPedeASenhaELevaAsMontagensJunto() throws Exception {
        String email = navegador.comConta();
        navegador.post("/api/montagens", """
                {"nome": "PC", "pecas": {"processador": "ryzen-5-7600"}}""").andExpect(status().isCreated());
        Long id = banco.queryForObject("select id from usuarios where email = ?", Long.class, email);

        navegador.post("/api/conta/exclusao", "{\"senha\": \"errada-123\"}")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("A senha não confere."));
        assertThat(montagensDe(id)).isEqualTo(1);

        navegador.post("/api/conta/exclusao", "{\"senha\": \"%s\"}".formatted(SENHA)).andExpect(status().isNoContent());

        assertThat(montagensDe(id)).isZero();
        navegador.get("/api/sessao").andExpect(jsonPath("$.conta").value(nullValue()));
        navegador.entrar(email, SENHA).andExpect(status().isUnauthorized());
        navegador.cadastrar("De volta", email, SENHA).andExpect(status().isCreated());
    }

    @Test
    void apagarContaSemLoginEhNegado() throws Exception {
        navegador.post("/api/conta/exclusao", "{\"senha\": \"%s\"}".formatted(SENHA))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Entre na sua conta para continuar."));
    }

    @Test
    void apagarAContaFechaElaNosOutrosNavegadores() throws Exception {
        String email = navegador.comConta();
        Navegador outro = new Navegador(mvc);
        outro.entrar(email, SENHA).andExpect(status().isOk());
        assertThat(sessoesDe(email)).isEqualTo(2);

        navegador.post("/api/conta/exclusao", "{\"senha\": \"%s\"}".formatted(SENHA)).andExpect(status().isNoContent());

        assertThat(sessoesDe(email)).isZero();
        outro.get("/api/sessao").andExpect(jsonPath("$.conta").value(nullValue()));
    }

    private Integer sessoesDe(String email) {
        return banco.queryForObject("select count(*) from spring_session where principal_name = ?", Integer.class,
                email);
    }

    private Integer montagensDe(Long usuarioId) {
        return banco.queryForObject("select count(*) from montagens_salvas where usuario_id = ?", Integer.class,
                usuarioId);
    }
}

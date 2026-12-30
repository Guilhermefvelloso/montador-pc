package com.montadorpc.salvas;

import static com.montadorpc.Navegador.SENHA;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import com.jayway.jsonpath.JsonPath;
import com.montadorpc.Navegador;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/** Salvar, abrir, mudar e apagar montagens, cada pessoa só com as próprias. */
@SpringBootTest
@AutoConfigureMockMvc
class MontagemSalvaTest {

    private static final String PC = """
            {"nome": "%s", "pecas": {"processador": "ryzen-7-5700x", "memoria": "hyperx-fury-rgb-ddr4-32gb", "kits": 2}}""";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate banco;

    private Navegador ana;

    @BeforeEach
    void entrar() throws Exception {
        ana = new Navegador(mvc);
        ana.comConta();
    }

    @AfterEach
    void tirarPecaDeTeste() {
        banco.update("delete from pecas where codigo = 'fonte-de-teste'");
    }

    @Test
    void salvaListaEAbre() throws Exception {
        String id = salvar(ana, "  PC da sala ");

        ana.get("/api/montagens")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nome").value("PC da sala"))
                .andExpect(jsonPath("$[0].atualizadaEm").exists());
        ana.get("/api/montagens/" + id)
                .andExpect(jsonPath("$.montagem.pecas[*].codigo",
                        contains("ryzen-7-5700x", "hyperx-fury-rgb-ddr4-32gb")))
                .andExpect(jsonPath("$.montagem.kitsDeMemoria").value(2))
                .andExpect(jsonPath("$.montagem.total").value(2399.70)) // 1099,90 + 2 x 649,90
                .andExpect(jsonPath("$.montagem.completa").value(false))
                .andExpect(jsonPath("$.foraDoCatalogo", hasSize(0)));
    }

    @Test
    void renomearNaoMexeNasPecas() throws Exception {
        String id = salvar(ana, "Antigo");

        ana.patch("/api/montagens/" + id, "{\"nome\": \"Novo\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Novo"))
                .andExpect(jsonPath("$.montagem.pecas", hasSize(2)));
    }

    @Test
    void salvarPorCimaTrocaAsPecasESalvarComoNovaCriaOutra() throws Exception {
        String id = salvar(ana, "PC");
        String outro = """
                {"nome": "PC", "pecas": {"processador": "ryzen-5-7600"}}""";

        ana.put("/api/montagens/" + id, outro)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.montagem.pecas[*].codigo", contains("ryzen-5-7600")))
                .andExpect(jsonPath("$.montagem.kitsDeMemoria").value(1));
        ana.get("/api/montagens").andExpect(jsonPath("$", hasSize(1)));

        ana.post("/api/montagens", outro).andExpect(status().isCreated());
        ana.get("/api/montagens").andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void aMexidaPorUltimoVemPrimeiro() throws Exception {
        String primeira = salvar(ana, "Primeira");
        esperarORelogioAndar();
        salvar(ana, "Segunda");
        ana.get("/api/montagens").andExpect(jsonPath("$[*].nome", contains("Segunda", "Primeira")));

        esperarORelogioAndar();
        ana.patch("/api/montagens/" + primeira, "{\"nome\": \"Primeira, mexida\"}");
        ana.get("/api/montagens").andExpect(jsonPath("$[*].nome", contains("Primeira, mexida", "Segunda")));
    }

    @Test
    void apagar() throws Exception {
        String id = salvar(ana, "PC");
        ana.delete("/api/montagens/" + id).andExpect(status().isNoContent());
        ana.get("/api/montagens/" + id).andExpect(status().isNotFound());
        ana.get("/api/montagens").andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void aMontagemDeOutraPessoaResponde404() throws Exception {
        String id = salvar(ana, "PC da Ana");
        Navegador bia = new Navegador(mvc);
        bia.comConta();

        String caminho = "/api/montagens/" + id;
        bia.get(caminho).andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Essa montagem não existe ou não é sua."));
        bia.put(caminho, PC.formatted("Peguei")).andExpect(status().isNotFound());
        bia.patch(caminho, "{\"nome\": \"Peguei\"}").andExpect(status().isNotFound());
        bia.delete(caminho).andExpect(status().isNotFound());
        bia.get("/api/montagens").andExpect(jsonPath("$", hasSize(0)));

        ana.get(caminho).andExpect(status().isOk()).andExpect(jsonPath("$.nome").value("PC da Ana"));
    }

    @Test
    void semLoginResponde401EmTudo() throws Exception {
        String id = salvar(ana, "PC");
        Navegador visitante = new Navegador(mvc);
        for (HttpMethod metodo : new HttpMethod[] {HttpMethod.GET, HttpMethod.PUT, HttpMethod.PATCH, HttpMethod.DELETE}) {
            visitante.pedir(metodo, "/api/montagens/" + id, PC.formatted("X"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.title").value("Entre na sua conta"))
                    .andExpect(jsonPath("$.detail").value("Entre na sua conta para continuar."));
        }
        visitante.get("/api/montagens").andExpect(status().isUnauthorized());
        visitante.post("/api/montagens", PC.formatted("X")).andExpect(status().isUnauthorized());
    }

    @Test
    void pecaQueSaiuDoCatalogoNaoImpedeDeAbrirETotalUsaOPrecoDeHoje() throws Exception {
        banco.update("""
                insert into pecas (tipo, codigo, nome, marca, preco, potencia_watts, certificacao)
                values ('FONTE', 'fonte-de-teste', 'Fonte de teste', 'Teste', 300.00, 600, '80 Plus')""");
        String json = ana.post("/api/montagens", """
                {"nome": "PC", "pecas": {"processador": "ryzen-5-7600", "fonte": "fonte-de-teste"}}""")
                .andExpect(jsonPath("$.montagem.total").value(1599.90))
                .andReturn().getResponse().getContentAsString();
        String caminho = "/api/montagens/" + JsonPath.read(json, "$.id");

        banco.update("update pecas set preco = 500.00 where codigo = 'fonte-de-teste'");
        ana.get(caminho).andExpect(jsonPath("$.montagem.total").value(1799.90));

        banco.update("delete from pecas where codigo = 'fonte-de-teste'");
        ana.get(caminho)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.montagem.total").value(1299.90))
                .andExpect(jsonPath("$.montagem.pecas[*].codigo", contains("ryzen-5-7600")))
                .andExpect(jsonPath("$.foraDoCatalogo[0].tipo").value("FONTE"))
                .andExpect(jsonPath("$.foraDoCatalogo[0].codigo").value("fonte-de-teste"));
        ana.get("/api/montagens").andExpect(jsonPath("$[0].foraDoCatalogo", hasSize(1)));
        // dá para renomear sem perder a informação de qual peça faltou
        ana.patch(caminho, "{\"nome\": \"Outro nome\"}").andExpect(jsonPath("$.foraDoCatalogo", hasSize(1)));
    }

    @Test
    void naoSalvaSemNomeSemPecasOuComCodigoErrado() throws Exception {
        ana.post("/api/montagens", PC.formatted(" "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome").value("Dê um nome para a montagem."));
        ana.post("/api/montagens", PC.formatted("a".repeat(81))).andExpect(status().isBadRequest());
        ana.post("/api/montagens", "{\"nome\": \"PC\", \"pecas\": {}}")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail", containsString("pelo menos uma peça")));
        ana.post("/api/montagens", "{\"nome\": \"PC\", \"pecas\": {\"processador\": \"nao-existe\"}}")
                .andExpect(status().isNotFound());
        ana.post("/api/montagens", "{\"nome\": \"PC\", \"pecas\": {\"processador\": \"corsair-vs650\"}}")
                .andExpect(status().isUnprocessableContent());
        ana.post("/api/montagens", "{\"nome\": \"PC\", \"pecas\": {\"processador\": \"ryzen-5-7600\", \"kits\": 9}}")
                .andExpect(status().isBadRequest());
        ana.get("/api/montagens").andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void contaApagadaEmOutroNavegadorPedeParaEntrarDeNovo() throws Exception {
        Navegador casa = new Navegador(mvc);
        String email = casa.comConta();
        Navegador trabalho = new Navegador(mvc);
        trabalho.entrar(email, SENHA).andExpect(status().isOk());

        casa.post("/api/conta/exclusao", "{\"senha\": \"%s\"}".formatted(SENHA)).andExpect(status().isNoContent());

        trabalho.post("/api/montagens", PC.formatted("PC")).andExpect(status().isUnauthorized());
        trabalho.get("/api/sessao").andExpect(jsonPath("$.conta").doesNotExist());
    }

    /** No Windows ele anda aos saltos, e o teste é rápido a ponto de duas mexidas caírem na mesma hora. */
    private static void esperarORelogioAndar() {
        Instant antes = Instant.now();
        while (!Instant.now().isAfter(antes)) {
            Thread.onSpinWait();
        }
    }

    private static String salvar(Navegador navegador, String nome) throws Exception {
        String json = navegador.post("/api/montagens", PC.formatted(nome)).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, "$.id").toString();
    }
}

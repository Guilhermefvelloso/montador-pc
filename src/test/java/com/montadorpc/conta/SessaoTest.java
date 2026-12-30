package com.montadorpc.conta;

import static com.montadorpc.Navegador.SENHA;
import static com.montadorpc.Navegador.emailNovo;
import static com.montadorpc.conta.NavegadorNaRede.CSRF;
import static com.montadorpc.conta.NavegadorNaRede.SESSAO;
import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpResponse;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;

/** Os cookies de verdade, com o servidor ligado e o Secure ativado como no site publicado. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "COOKIE_SEGURO=true")
class SessaoTest {

    @LocalServerPort
    private int porta;

    @Autowired
    private JdbcTemplate banco;

    private final NavegadorNaRede ana = new NavegadorNaRede();

    /** Aqui todos os pedidos vêm do mesmo endereço. */
    @BeforeEach
    void esquecerOsCadastrosDosOutrosTestes() {
        banco.update("delete from limites");
    }

    @Test
    void cookieDaSessaoEhProtegidoEOIdMudaNoLogin() throws Exception {
        String email = emailNovo();
        String csrf = cookie(ana.pedir(porta, "GET", "/api/sessao", null), CSRF);
        assertThat(csrf).contains("SameSite=Strict", "Secure").doesNotContain("HttpOnly"); // o React precisa ler

        HttpResponse<String> cadastro = ana.cadastrar(porta, email);
        assertThat(cadastro.statusCode()).isEqualTo(201);
        assertThat(cookie(cadastro, SESSAO)).contains("HttpOnly", "SameSite=Strict", "Secure");
        String sessaoAntiga = ana.cookies.get(SESSAO);
        String tokenAntigo = ana.cookies.get(CSRF);

        assertThat(ana.entrar(porta, email, SENHA).statusCode()).isEqualTo(200);
        assertThat(ana.cookies.get(SESSAO)).isNotEqualTo(sessaoAntiga);
        assertThat(ana.cookies.get(CSRF)).isNotEqualTo(tokenAntigo);
        assertThat(ana.conta(porta)).contains(email);

        String sessaoNova = ana.cookies.put(SESSAO, sessaoAntiga);
        assertThat(ana.conta(porta)).contains("\"conta\":null");

        ana.cookies.put(SESSAO, sessaoNova);
        HttpResponse<String> saida = ana.pedir(porta, "DELETE", "/api/sessao", null);
        assertThat(saida.statusCode()).isEqualTo(204);
        assertThat(ana.cookies).doesNotContainKey(SESSAO);
        ana.cookies.put(SESSAO, sessaoNova); // a sessão morreu no servidor, não só no navegador
        assertThat(ana.conta(porta)).contains("\"conta\":null");
    }

    @Test
    void oTokenCsrfPrecisaVirNoCabecalho() throws Exception {
        ana.conta(porta);

        ana.mandaToken = false;
        HttpResponse<String> sem = ana.entrar(porta, "x@teste.com", "qualquer-uma");
        assertThat(sem.statusCode()).isEqualTo(403);
        assertThat(sem.headers().firstValue("Content-Type")).contains("application/problem+json");

        ana.mandaToken = true;
        assertThat(ana.entrar(porta, "x@teste.com", "qualquer-uma").statusCode()).isEqualTo(401);
    }

    /** Sem um proxy na frente, o cabeçalho é só um texto que qualquer programa escreve. */
    @Test
    void semProxyNinguemEscolheOProprioEndereco() throws Exception {
        for (int i = 0; i < LimiteDeCadastros.MAXIMO; i++) {
            ana.encaminhadoDe = "203.0.113." + i;
            assertThat(ana.cadastrar(porta, emailNovo()).statusCode()).isEqualTo(201);
        }
        ana.encaminhadoDe = "203.0.113.200";
        assertThat(ana.cadastrar(porta, emailNovo()).statusCode()).isEqualTo(429);
    }

    @Test
    void telasEFotosNaoConsultamASessaoNoBanco() throws Exception {
        String email = emailNovo();
        ana.cadastrar(porta, email);
        long antes = ultimoUso(email);
        Thread.sleep(5);

        for (String igualParaTodos : List.of("/", "/montador", "/assets/teste-abc123.js", "/pecas/teste.webp",
                "/api/pecas", "/api/montagem/prontas")) {
            HttpResponse<String> resposta = ana.pedir(porta, "GET", igualParaTodos, null);
            assertThat(resposta.statusCode()).isEqualTo(200);
            assertThat(resposta.headers().allValues("Set-Cookie")).isEmpty();
        }
        assertThat(ultimoUso(email)).isEqualTo(antes);

        ana.conta(porta);
        assertThat(ultimoUso(email)).isGreaterThan(antes);
    }

    private long ultimoUso(String email) {
        return banco.queryForObject("select last_access_time from spring_session where principal_name = ?",
                Long.class, email);
    }

    private static String cookie(HttpResponse<String> resposta, String nome) {
        List<String> achados = resposta.headers().allValues("Set-Cookie").stream()
                .filter(c -> c.startsWith(nome + "=") && !c.startsWith(nome + "=;")).toList();
        assertThat(achados).as("cookie " + nome).hasSize(1);
        return achados.getFirst();
    }
}

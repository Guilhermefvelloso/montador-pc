package com.montadorpc.conta;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.montadorpc.Navegador;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

/** Os cookies de verdade, com o servidor ligado e o Secure ativado como no site publicado. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "COOKIE_SEGURO=true")
class SessaoTest {

    private static final String SESSAO = "MONTADOR_SESSAO";
    private static final String CSRF = "MONTADOR_XSRF";

    @LocalServerPort
    private int porta;

    private final HttpClient http = HttpClient.newHttpClient();
    private final Map<String, String> cookies = new HashMap<>();

    @Test
    void cookieDaSessaoEhProtegidoEOIdMudaNoLogin() throws Exception {
        String email = Navegador.emailNovo();
        String csrf = cookie(pedir("GET", "/api/sessao", null, true), CSRF);
        assertThat(csrf).contains("SameSite=Strict", "Secure").doesNotContain("HttpOnly"); // o React precisa ler

        HttpResponse<String> cadastro = pedir("POST", "/api/conta", """
                {"nome": "Ana", "email": "%s", "senha": "%s"}""".formatted(email, Navegador.SENHA), true);
        assertThat(cadastro.statusCode()).isEqualTo(201);
        assertThat(cookie(cadastro, SESSAO)).contains("HttpOnly", "SameSite=Strict", "Secure");
        String sessaoAntiga = cookies.get(SESSAO);
        String tokenAntigo = cookies.get(CSRF);

        HttpResponse<String> login = pedir("POST", "/api/sessao", """
                {"email": "%s", "senha": "%s"}""".formatted(email, Navegador.SENHA), true);
        assertThat(login.statusCode()).isEqualTo(200);
        assertThat(cookies.get(SESSAO)).isNotEqualTo(sessaoAntiga);
        assertThat(cookies.get(CSRF)).isNotEqualTo(tokenAntigo);
        assertThat(pedir("GET", "/api/sessao", null, true).body()).contains(email);

        String sessaoNova = cookies.put(SESSAO, sessaoAntiga);
        assertThat(pedir("GET", "/api/sessao", null, true).body()).contains("\"conta\":null");

        cookies.put(SESSAO, sessaoNova);
        assertThat(pedir("DELETE", "/api/sessao", null, true).statusCode()).isEqualTo(204);
        cookies.put(SESSAO, sessaoNova); // a sessão morreu no servidor, não só no navegador
        assertThat(pedir("GET", "/api/sessao", null, true).body()).contains("\"conta\":null");
    }

    @Test
    void oTokenCsrfPrecisaVirNoCabecalho() throws Exception {
        pedir("GET", "/api/sessao", null, true);
        String corpo = "{\"email\": \"x@teste.com\", \"senha\": \"qualquer-uma\"}";

        HttpResponse<String> sem = pedir("POST", "/api/sessao", corpo, false);
        assertThat(sem.statusCode()).isEqualTo(403);
        assertThat(sem.headers().firstValue("Content-Type")).contains("application/problem+json");

        assertThat(pedir("POST", "/api/sessao", corpo, true).statusCode()).isEqualTo(401);
    }

    private HttpResponse<String> pedir(String metodo, String caminho, String json, boolean comToken) throws Exception {
        HttpRequest.Builder pedido = HttpRequest.newBuilder(URI.create("http://localhost:" + porta + caminho))
                .header("Content-Type", "application/json")
                .method(metodo, json == null ? BodyPublishers.noBody() : BodyPublishers.ofString(json));
        if (!cookies.isEmpty()) {
            pedido.header("Cookie", cookies.entrySet().stream()
                    .map(c -> c.getKey() + "=" + c.getValue()).collect(Collectors.joining("; ")));
        }
        if (comToken && cookies.containsKey(CSRF)) {
            pedido.header("X-XSRF-TOKEN", cookies.get(CSRF));
        }
        HttpResponse<String> resposta = http.send(pedido.build(), BodyHandlers.ofString());
        for (String novo : resposta.headers().allValues("Set-Cookie")) {
            String[] par = novo.split(";")[0].split("=", 2);
            if (par[1].isEmpty()) {
                cookies.remove(par[0]);
            } else {
                cookies.put(par[0], par[1]);
            }
        }
        return resposta;
    }

    private static String cookie(HttpResponse<String> resposta, String nome) {
        List<String> achados = resposta.headers().allValues("Set-Cookie").stream()
                .filter(c -> c.startsWith(nome + "=") && !c.startsWith(nome + "=;")).toList();
        assertThat(achados).as("cookie " + nome).hasSize(1);
        return achados.getFirst();
    }
}

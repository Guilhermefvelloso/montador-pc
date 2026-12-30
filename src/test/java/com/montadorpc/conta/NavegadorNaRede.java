package com.montadorpc.conta;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import com.montadorpc.Navegador;

/** Um navegador que fala com o servidor ligado, pela rede, e guarda os cookies de verdade. */
class NavegadorNaRede {

    static final String SESSAO = "MONTADOR_SESSAO";
    static final String CSRF = "MONTADOR_XSRF";

    private static final HttpClient HTTP = HttpClient.newHttpClient();

    final Map<String, String> cookies = new HashMap<>();
    boolean mandaToken = true;
    /** O cabeçalho em que um proxy escreve de onde veio o pedido. */
    String encaminhadoDe;

    HttpResponse<String> pedir(int porta, String metodo, String caminho, String json)
            throws IOException, InterruptedException {
        HttpRequest.Builder pedido = HttpRequest.newBuilder(URI.create("http://localhost:" + porta + caminho))
                .header("Content-Type", "application/json")
                .method(metodo, json == null ? BodyPublishers.noBody() : BodyPublishers.ofString(json));
        if (!cookies.isEmpty()) {
            pedido.header("Cookie", cookies.entrySet().stream()
                    .map(c -> c.getKey() + "=" + c.getValue()).collect(Collectors.joining("; ")));
        }
        if (mandaToken && cookies.containsKey(CSRF)) {
            pedido.header("X-XSRF-TOKEN", cookies.get(CSRF));
        }
        if (encaminhadoDe != null) {
            pedido.header("X-Forwarded-For", encaminhadoDe);
        }
        HttpResponse<String> resposta = HTTP.send(pedido.build(), BodyHandlers.ofString());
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

    /** Quem está logado nesta sessão, como o servidor responde. */
    String conta(int porta) throws IOException, InterruptedException {
        return pedir(porta, "GET", "/api/sessao", null).body();
    }

    HttpResponse<String> pedirConta(int porta, String email) throws IOException, InterruptedException {
        if (!cookies.containsKey(CSRF)) {
            conta(porta);
        }
        return pedir(porta, "POST", "/api/conta", """
                {"nome": "Ana", "email": "%s", "senha": "%s"}""".formatted(email, Navegador.SENHA));
    }

    HttpResponse<String> confirmar(int porta, String codigo) throws IOException, InterruptedException {
        return pedir(porta, "POST", "/api/conta/confirmacao", "{\"codigo\": \"%s\"}".formatted(codigo));
    }

    /** O cadastro inteiro, com o código do e-mail. Se o pedido for recusado, devolve a recusa. */
    HttpResponse<String> cadastrar(int porta, String email) throws IOException, InterruptedException {
        HttpResponse<String> pedido = pedirConta(porta, email);
        return pedido.statusCode() == 202 ? confirmar(porta, CarteiroDeMentira.codigoPara(email)) : pedido;
    }

    HttpResponse<String> entrar(int porta, String email, String senha) throws IOException, InterruptedException {
        if (!cookies.containsKey(CSRF)) {
            conta(porta);
        }
        return pedir(porta, "POST", "/api/sessao", """
                {"email": "%s", "senha": "%s"}""".formatted(email, senha));
    }
}

package com.montadorpc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.concurrent.atomic.AtomicInteger;

import com.montadorpc.conta.CarteiroDeMentira;
import jakarta.servlet.http.Cookie;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Um navegador de mentira: guarda o cookie da sessão entre um pedido e outro e manda o token CSRF. */
public class Navegador {

    public static final String SENHA = "senha-boa-123";

    /** O nome que o Spring Session usa sem um servidor ligado. O cookie de verdade é conferido no SessaoTest. */
    private static final String COOKIE = "SESSION";
    private static final AtomicInteger CONTADOR = new AtomicInteger();

    private final MockMvc mvc;
    /** Cada navegador vem de um endereço, para um teste não gastar o limite de cadastros do outro. */
    private final String endereco = "teste-" + CONTADOR.incrementAndGet();
    private Cookie sessao;

    public Navegador(MockMvc mvc) {
        this.mvc = mvc;
    }

    /** O banco é o mesmo em todos os testes, então cada conta usa um e-mail diferente. */
    public static String emailNovo() {
        return "pessoa" + CONTADOR.incrementAndGet() + "@teste.com";
    }

    public ResultActions pedir(HttpMethod metodo, String caminho, String json) throws Exception {
        MockHttpServletRequestBuilder pedido = request(metodo, caminho).with(csrf()).remoteAddress(endereco)
                .contentType(MediaType.APPLICATION_JSON).content(json == null ? "" : json);
        if (sessao != null) {
            pedido.cookie(sessao);
        }
        ResultActions resposta = mvc.perform(pedido);
        Cookie novo = resposta.andReturn().getResponse().getCookie(COOKIE);
        if (novo != null) {
            sessao = novo.getMaxAge() == 0 ? null : new Cookie(COOKIE, novo.getValue());
        }
        return resposta;
    }

    public ResultActions get(String caminho) throws Exception {
        return pedir(HttpMethod.GET, caminho, null);
    }

    public ResultActions post(String caminho, String json) throws Exception {
        return pedir(HttpMethod.POST, caminho, json);
    }

    public ResultActions put(String caminho, String json) throws Exception {
        return pedir(HttpMethod.PUT, caminho, json);
    }

    public ResultActions patch(String caminho, String json) throws Exception {
        return pedir(HttpMethod.PATCH, caminho, json);
    }

    public ResultActions delete(String caminho) throws Exception {
        return pedir(HttpMethod.DELETE, caminho, null);
    }

    /** Só preenche o formulário: o código vai por e-mail e a conta ainda não existe. */
    public ResultActions pedirConta(String nome, String email, String senha) throws Exception {
        return post("/api/conta", """
                {"nome": "%s", "email": "%s", "senha": "%s"}""".formatted(nome, email, senha));
    }

    public ResultActions confirmar(String codigo) throws Exception {
        return post("/api/conta/confirmacao", "{\"codigo\": \"%s\"}".formatted(codigo));
    }

    /** O cadastro inteiro, com o código do e-mail. */
    public ResultActions cadastrar(String nome, String email, String senha) throws Exception {
        pedirConta(nome, email, senha).andExpect(status().isAccepted());
        return confirmar(CarteiroDeMentira.codigoPara(email.strip().toLowerCase()));
    }

    public ResultActions entrar(String email, String senha) throws Exception {
        return post("/api/sessao", """
                {"email": "%s", "senha": "%s"}""".formatted(email, senha));
    }

    /** Cria uma conta qualquer e devolve o e-mail dela. */
    public String comConta() throws Exception {
        String email = emailNovo();
        cadastrar("Pessoa", email, SENHA).andExpect(status().isOk());
        return email;
    }

    /** O valor do cookie, ou null para quem ainda não entrou. */
    public String idDaSessao() {
        return sessao == null ? null : sessao.getValue();
    }

    public Cookie cookieDaSessao() {
        return sessao;
    }

    /** Outra aba do mesmo navegador. */
    public void usarSessao(String id) {
        sessao = new Cookie(COOKIE, id);
    }
}

package com.montadorpc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Um navegador de mentira: guarda a sessão entre um pedido e outro e manda o token CSRF. */
public class Navegador {

    public static final String SENHA = "senha-boa-123";

    private static final AtomicInteger CONTADOR = new AtomicInteger();

    private final MockMvc mvc;
    /** Cada navegador vem de um endereço, para um teste não gastar o limite de cadastros do outro. */
    private final String endereco = "teste-" + CONTADOR.incrementAndGet();
    private MockHttpSession sessao = new MockHttpSession();

    public Navegador(MockMvc mvc) {
        this.mvc = mvc;
    }

    /** O banco é o mesmo em todos os testes, então cada conta usa um e-mail diferente. */
    public static String emailNovo() {
        return "pessoa" + CONTADOR.incrementAndGet() + "@teste.com";
    }

    public ResultActions pedir(HttpMethod metodo, String caminho, String json) throws Exception {
        if (sessao.isInvalid()) { // saiu da conta: o próximo pedido começa outra sessão
            sessao = new MockHttpSession();
        }
        return mvc.perform(request(metodo, caminho).session(sessao).with(csrf()).with(this::mandarIdDaSessao)
                .contentType(MediaType.APPLICATION_JSON).content(json == null ? "" : json));
    }

    /** Como o cookie faz no navegador: sem isso, o Spring não troca o id no login. */
    private MockHttpServletRequest mandarIdDaSessao(MockHttpServletRequest pedido) {
        pedido.setRequestedSessionId(sessao.getId());
        pedido.setRemoteAddr(endereco);
        return pedido;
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

    public ResultActions cadastrar(String nome, String email, String senha) throws Exception {
        return post("/api/conta", """
                {"nome": "%s", "email": "%s", "senha": "%s"}""".formatted(nome, email, senha));
    }

    public ResultActions entrar(String email, String senha) throws Exception {
        return post("/api/sessao", """
                {"email": "%s", "senha": "%s"}""".formatted(email, senha));
    }

    /** Cria uma conta qualquer e devolve o e-mail dela. */
    public String comConta() throws Exception {
        String email = emailNovo();
        cadastrar("Pessoa", email, SENHA).andExpect(status().isCreated());
        return email;
    }

    public String idDaSessao() {
        return sessao.getId();
    }
}

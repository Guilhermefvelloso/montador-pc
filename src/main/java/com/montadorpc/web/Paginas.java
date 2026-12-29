package com.montadorpc.web;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.context.request.WebRequest;

/**
 * Cada tela tem o próprio endereço, e quem escolhe a tela é o React. Abrir ou recarregar
 * qualquer um deles entrega o mesmo index.html. Tela nova: acrescente aqui e no App.jsx.
 */
@Controller
class Paginas {

    @GetMapping({"/montador", "/montador/{tipo}", "/montador/{tipo}/{codigo}",
            "/por-orcamento", "/entrar", "/criar-conta", "/minhas-montagens", "/creditos"})
    String tela() {
        return "forward:/index.html";
    }

    /** O navegador pede "text/html" ao abrir uma página; o fetch, as imagens e os scripts, não. */
    static boolean pediuUmaTela(String caminho, WebRequest pedido) {
        String aceita = pedido.getHeader(HttpHeaders.ACCEPT);
        return aceita != null && aceita.contains("text/html") && !caminho.startsWith("api/");
    }
}

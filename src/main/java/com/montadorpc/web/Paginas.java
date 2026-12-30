package com.montadorpc.web;

import java.util.List;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Cada tela tem o próprio endereço, e quem escolhe a tela é o React. Abrir ou recarregar
 * qualquer um deles entrega o mesmo index.html. Tela nova: acrescente aqui e no App.jsx.
 */
@Configuration
class Paginas implements WebMvcConfigurer {

    static final List<String> TELAS = List.of("/montador", "/montador/{tipo}", "/montador/{tipo}/{codigo}",
            "/por-orcamento", "/entrar", "/criar-conta", "/minhas-montagens", "/configuracoes", "/creditos");

    @Override
    public void addViewControllers(ViewControllerRegistry enderecos) {
        TELAS.forEach(tela -> enderecos.addViewController(tela).setViewName("forward:/index.html"));
    }

    /** O navegador pede "text/html" ao abrir uma página; o fetch, as imagens e os scripts, não. */
    static boolean pediuUmaTela(String caminho, WebRequest pedido) {
        String aceita = pedido.getHeader(HttpHeaders.ACCEPT);
        return aceita != null && aceita.contains("text/html") && !caminho.startsWith("/api/");
    }
}

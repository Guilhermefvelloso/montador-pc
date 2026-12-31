package com.montadorpc.web;

import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.FlashMapManager;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.support.AbstractFlashMapManager;

/**
 * Telas, fotos e catálogo são iguais para todo mundo e só mudam em uma publicação nova. Por isso
 * a CDN na frente do site pode guardar essas respostas, e a página abre logo mesmo com o Java dormindo.
 */
@Configuration
class LeituraPublica implements WebMvcConfigurer {

    /** O build põe um código do conteúdo no nome de cada arquivo: se ele muda, o nome muda. */
    private static final String ARQUIVOS = "/assets/**";
    private static final String FOTOS = "/pecas/**";

    /** O que sai sem cookie nenhum. Nada que dependa de quem está logado pode entrar aqui. */
    static final String[] ENDERECOS = Stream.concat(
            Stream.of("/", "/index.html", "/favicon.svg", ARQUIVOS, FOTOS, "/api/pecas/**", "/api/montagem/**"),
            Paginas.TELAS.stream()).toArray(String[]::new);

    /** Este cabeçalho é só da CDN; o navegador segue o Cache-Control. */
    private static final String PARA_A_CDN = "CDN-Cache-Control";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry arquivos) {
        arquivos.addResourceHandler(ARQUIVOS).addResourceLocations("classpath:/static/assets/")
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic().immutable());
        arquivos.addResourceHandler(FOTOS).addResourceLocations("classpath:/static/pecas/")
                .setUseLastModified(false)
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePublic());
    }

    @Override
    public void addInterceptors(InterceptorRegistry interceptadores) {
        interceptadores.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object quem) {
                res.setHeader(HttpHeaders.CACHE_CONTROL, "public, max-age=0, must-revalidate");
                // depois de 10 minutos, a CDN entrega a cópia que tem e busca a nova por trás
                res.setHeader(PARA_A_CDN, "max-age=600, stale-while-revalidate=2592000");
                return true;
            }
        }).addPathPatterns(List.of(ENDERECOS));
    }

    /**
     * O Spring procura na sessão, a cada pedido, recados deixados por um redirecionamento. O site não
     * usa isso, e a procura iria ao banco até para entregar uma foto.
     */
    @Bean
    FlashMapManager flashMapManager() {
        return new AbstractFlashMapManager() {
            @Override
            protected List<FlashMap> retrieveFlashMaps(HttpServletRequest req) {
                return null;
            }

            @Override
            protected void updateFlashMaps(List<FlashMap> recados, HttpServletRequest req, HttpServletResponse res) {
                // nada para guardar
            }
        };
    }

    /** Um erro não pode ficar guardado como se fosse a resposta certa. */
    static void naoGuardar(HttpServletResponse res) {
        res.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        res.setHeader(PARA_A_CDN, "no-store");
    }
}

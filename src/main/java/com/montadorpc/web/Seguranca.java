package com.montadorpc.web;

import java.time.Clock;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;

/** Login por sessão e proteção CSRF. Montar, ver peças e a documentação da API são abertos. */
@Configuration
class Seguranca {

    /** Só leitura, igual para todo mundo. Sem token CSRF, a resposta não leva cookie e a CDN pode guardar. */
    @Bean
    @Order(1)
    SecurityFilterChain filtrosDaLeitura(HttpSecurity http) {
        return http
                .securityMatchers(pedidos -> List.of(HttpMethod.GET, HttpMethod.HEAD, HttpMethod.OPTIONS)
                        .forEach(metodo -> pedidos.requestMatchers(metodo, LeituraPublica.ENDERECOS)))
                .authorizeHttpRequests(pedidos -> pedidos.anyRequest().permitAll())
                .csrf(AbstractHttpConfigurer::disable)
                .headers(cabecalhos -> cabecalhos.cacheControl(HeadersConfigurer.CacheControlConfig::disable))
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .build();
    }

    @Bean
    SecurityFilterChain filtros(HttpSecurity http, CsrfTokenRepository csrf, ErrosDeSeguranca erros) {
        return http
                .authorizeHttpRequests(pedidos -> pedidos
                        // criar a conta é de quem ainda não entrou; o resto dela, só de quem entrou
                        .requestMatchers(HttpMethod.POST, "/api/conta", "/api/conta/confirmacao").permitAll()
                        .requestMatchers("/api/montagens/**", "/api/conta/**").authenticated()
                        .anyRequest().permitAll())
                .csrf(c -> c.spa().csrfTokenRepository(csrf))
                .exceptionHandling(e -> e.authenticationEntryPoint(erros).accessDeniedHandler(erros))
                // entrar e sair ficam no ContaController; nada de páginas prontas do Spring
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .build();
    }

    /** O React lê este cookie e devolve o valor em um cabeçalho, coisa que outro site não consegue fazer. */
    @Bean
    CsrfTokenRepository csrf(@Value("${server.servlet.session.cookie.secure}") boolean seguro) {
        CookieCsrfTokenRepository tokens = CookieCsrfTokenRepository.withHttpOnlyFalse();
        tokens.setCookieName("MONTADOR_XSRF");
        tokens.setCookieCustomizer(cookie -> cookie.secure(seguro).sameSite("Strict"));
        return tokens;
    }

    @Bean
    AuthenticationManager autenticador(UserDetailsService contas, PasswordEncoder senhas) {
        DaoAuthenticationProvider login = new DaoAuthenticationProvider(contas);
        login.setPasswordEncoder(senhas);
        return new ProviderManager(login);
    }

    @Bean
    PasswordEncoder senhas() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    Clock relogio() {
        return Clock.systemUTC();
    }
}

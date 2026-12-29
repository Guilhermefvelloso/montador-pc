package com.montadorpc.conta;

import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.CompositeLogoutHandler;
import org.springframework.security.web.authentication.logout.CookieClearingLogoutHandler;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.CompositeSessionAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfLogoutHandler;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.stereotype.Component;

/** Abre e fecha a sessão do navegador. */
@Component
class Sessao {

    private final SecurityContextRepository contextos = new HttpSessionSecurityContextRepository();
    private final SessionAuthenticationStrategy aoEntrar;
    private final LogoutHandler aoSair;

    Sessao(CsrfTokenRepository csrf, @Value("${server.servlet.session.cookie.name}") String cookie) {
        // sem nome de atributo, o token novo é gerado na hora e o cookie já vai na resposta do login
        XorCsrfTokenRequestAttributeHandler tokenNaHora = new XorCsrfTokenRequestAttributeHandler();
        tokenNaHora.setCsrfRequestAttributeName(null);
        CsrfAuthenticationStrategy trocarToken = new CsrfAuthenticationStrategy(csrf);
        trocarToken.setRequestHandler(tokenNaHora);

        this.aoEntrar = new CompositeSessionAuthenticationStrategy(
                List.of(new ChangeSessionIdAuthenticationStrategy(), trocarToken));
        this.aoSair = new CompositeLogoutHandler(new CsrfLogoutHandler(csrf), new SecurityContextLogoutHandler(),
                new CookieClearingLogoutHandler(cookie));
    }

    /** Troca o id da sessão: quem conhecia o id antigo não entra junto. */
    void abrir(Authentication pessoa, HttpServletRequest req, HttpServletResponse res) {
        aoEntrar.onAuthentication(pessoa, req, res);
        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(pessoa);
        SecurityContextHolder.setContext(contexto);
        contextos.saveContext(contexto, req, res);
    }

    void fechar(HttpServletRequest req, HttpServletResponse res) {
        aoSair.logout(req, res, SecurityContextHolder.getContext().getAuthentication());
    }
}

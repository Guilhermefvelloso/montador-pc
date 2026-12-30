package com.montadorpc.conta;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.CompositeLogoutHandler;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfLogoutHandler;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.session.FindByIndexNameSessionRepository;
import org.springframework.session.Session;
import org.springframework.stereotype.Component;

/** Abre e fecha a sessão do navegador. Quem guarda a sessão no banco e cuida do cookie é o Spring Session. */
@Component
class Sessao {

    private static final String CODIGO = "codigo";

    private final SecurityContextRepository contextos = new HttpSessionSecurityContextRepository();
    private final FindByIndexNameSessionRepository<? extends Session> guardadas;
    private final CsrfAuthenticationStrategy trocarToken;
    private final LogoutHandler aoSair;

    Sessao(FindByIndexNameSessionRepository<? extends Session> guardadas, CsrfTokenRepository csrf) {
        this.guardadas = guardadas;
        // sem nome de atributo, o token novo é gerado na hora e o cookie já vai na resposta do login
        XorCsrfTokenRequestAttributeHandler tokenNaHora = new XorCsrfTokenRequestAttributeHandler();
        tokenNaHora.setCsrfRequestAttributeName(null);
        this.trocarToken = new CsrfAuthenticationStrategy(csrf);
        this.trocarToken.setRequestHandler(tokenNaHora);
        this.aoSair = new CompositeLogoutHandler(new CsrfLogoutHandler(csrf), new SecurityContextLogoutHandler());
    }

    /** Joga fora a sessão antiga e começa outra: quem conhecia o id antigo não entra junto. */
    void abrir(Authentication pessoa, HttpServletRequest req, HttpServletResponse res) {
        HttpSession antiga = req.getSession(false);
        if (antiga != null) {
            antiga.invalidate();
        }
        trocarToken.onAuthentication(pessoa, req, res);
        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(pessoa);
        SecurityContextHolder.setContext(contexto);
        contextos.saveContext(contexto, req, res);
    }

    void fechar(HttpServletRequest req, HttpServletResponse res) {
        aoSair.logout(req, res, SecurityContextHolder.getContext().getAuthentication());
    }

    /** Fecha nos outros navegadores também: de uma conta apagada, não sobra nem a sessão. */
    void fecharTodas(String email, HttpServletRequest req, HttpServletResponse res) {
        fechar(req, res);
        guardadas.findByPrincipalName(email).keySet().forEach(guardadas::deleteById);
    }

    /** O código em andamento vale só para o navegador que tem esta sessão. */
    String codigo(HttpServletRequest req) {
        HttpSession sessao = req.getSession(false);
        return sessao == null ? null : (String) sessao.getAttribute(CODIGO);
    }

    void guardarCodigo(String id, HttpServletRequest req) {
        req.getSession().setAttribute(CODIGO, id);
    }

    void esquecerCodigo(HttpServletRequest req) {
        HttpSession sessao = req.getSession(false);
        if (sessao != null) {
            sessao.removeAttribute(CODIGO);
        }
    }
}

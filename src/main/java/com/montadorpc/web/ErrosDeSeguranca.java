package com.montadorpc.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

/** Os filtros de segurança rodam antes dos controllers; aqui os erros deles vão para o {@link ErrosDaApi}. */
@Component
class ErrosDeSeguranca implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final HandlerExceptionResolver erros;

    ErrosDeSeguranca(@Qualifier("handlerExceptionResolver") HandlerExceptionResolver erros) {
        this.erros = erros;
    }

    @Override
    public void commence(HttpServletRequest req, HttpServletResponse res, AuthenticationException e) {
        erros.resolveException(req, res, null, e);
    }

    @Override
    public void handle(HttpServletRequest req, HttpServletResponse res, AccessDeniedException e) {
        erros.resolveException(req, res, null, e);
    }
}

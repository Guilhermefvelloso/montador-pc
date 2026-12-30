package com.montadorpc.conta;

import org.springframework.context.annotation.Primary;
import org.springframework.security.authentication.password.CompromisedPasswordChecker;
import org.springframework.security.authentication.password.CompromisedPasswordDecision;
import org.springframework.stereotype.Component;

/** No lugar do serviço de senhas vazadas: os testes não dependem da internet. */
@Primary
@Component
class VazadasDeMentira implements CompromisedPasswordChecker {

    static final String VAZADA = "senha-que-vazou";

    @Override
    public CompromisedPasswordDecision check(String senha) {
        return new CompromisedPasswordDecision(VAZADA.equals(senha));
    }
}

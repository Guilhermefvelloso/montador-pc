package com.montadorpc.conta;

import java.time.Duration;

import org.springframework.stereotype.Component;

/**
 * Trava um e-mail por alguns minutos depois de várias senhas erradas seguidas.
 * Vale também para e-mail sem conta, para a trava não revelar quem tem cadastro.
 */
@Component
class LimiteDeTentativas {

    static final int MAXIMO = 5;
    static final Duration ESPERA = Duration.ofMinutes(10);

    private final Contador contador;

    LimiteDeTentativas(Contador contador) {
        this.contador = contador;
    }

    /**
     * Conta a tentativa antes de a senha ser conferida, para vários pedidos ao
     * mesmo tempo não furarem o limite. Se der certo, {@link #zerar} desfaz.
     */
    void contar(String email) {
        contador.contar("senha " + email, MAXIMO, ESPERA, true);
    }

    void zerar(String email) {
        contador.zerar("senha " + email);
    }
}

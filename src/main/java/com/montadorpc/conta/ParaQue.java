package com.montadorpc.conta;

/** O que um código do e-mail autoriza. Um não serve no lugar do outro. */
enum ParaQue {
    /** Criar a conta. */
    CADASTRO,
    /** Confirmar o e-mail de uma conta antiga, na hora de entrar. */
    LOGIN,
    /** Trocar a senha esquecida. */
    SENHA,
    /** Trocar o e-mail da conta. */
    EMAIL
}

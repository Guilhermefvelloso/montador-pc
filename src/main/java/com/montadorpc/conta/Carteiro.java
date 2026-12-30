package com.montadorpc.conta;

/** Quem leva os e-mails. Nos testes, um de mentira só guarda o que recebeu. */
interface Carteiro {

    /** Falso no site publicado sem as variáveis de ambiente do e-mail. */
    boolean disponivel();

    /** Só volta depois que o servidor de e-mail aceitou: publicado, o que fica para depois da resposta se perde. */
    void entregar(Carta carta) throws SemCorreioException;
}

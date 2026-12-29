package com.montadorpc.montagem;

import java.util.Optional;

/**
 * Uma regra que olha a montagem e diz se algo não combina.
 *
 * <p>Para criar uma regra nova, basta uma classe com {@code @Component} no
 * pacote {@code regras}: o {@link Verificador} recebe todas pelo Spring.
 * Se as peças que ela compara ainda não foram escolhidas, não há problema.
 */
public interface RegraDeCompatibilidade {

    Optional<Problema> verificar(Montagem montagem);
}

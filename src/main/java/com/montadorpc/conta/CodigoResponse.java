package com.montadorpc.conta;

/**
 * O código que este navegador está esperando.
 *
 * @param email      com parte escondida, como g***@gmail.com
 * @param reenviarEm segundos até poder pedir outro
 */
public record CodigoResponse(String para, String email, long reenviarEm) {
}

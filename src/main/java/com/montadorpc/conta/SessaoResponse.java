package com.montadorpc.conta;

/**
 * Quem está usando o site agora.
 *
 * @param conta    nula para visitante
 * @param codigo   nulo quando nenhum código foi pedido neste navegador
 * @param cadastro falso quando o site não tem como mandar e-mail, e por isso não cria conta
 */
public record SessaoResponse(ContaResponse conta, CodigoResponse codigo, boolean cadastro) {
}

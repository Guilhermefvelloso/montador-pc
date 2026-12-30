package com.montadorpc.conta;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Duration;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

/** Impede que o mesmo endereço de internet crie contas em massa. */
@Component
class LimiteDeCadastros {

    /** Folga para várias pessoas na mesma rede, como em uma faculdade. */
    static final int MAXIMO = 10;
    static final Duration PERIODO = Duration.ofHours(1);

    private static final Pattern IPV6 = Pattern.compile("[0-9a-fA-F:.]*:[0-9a-fA-F:.]*");

    private final Contador contador;

    LimiteDeCadastros(Contador contador) {
        this.contador = contador;
    }

    void contar(String endereco) {
        contador.contar("cadastro " + rede(endereco), MAXIMO, PERIODO, false);
    }

    /**
     * Em IPv6, cada casa recebe um bloco inteiro de endereços e troca o final quando quiser.
     * Conta só a primeira metade (/64), que é a da rede.
     */
    static String rede(String endereco) {
        if (!IPV6.matcher(endereco).matches()) {
            return endereco;
        }
        try {
            InetAddress lido = InetAddress.getByName(endereco); // só lê o texto, não consulta a internet
            byte[] partes = lido.getAddress();
            return partes.length == 16 ? HexFormat.of().formatHex(Arrays.copyOf(partes, 8)) : lido.getHostAddress();
        } catch (UnknownHostException e) {
            return endereco;
        }
    }
}

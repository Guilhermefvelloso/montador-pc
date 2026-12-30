package com.montadorpc.conta;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Duration;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

/** Impede que o site seja usado para encher a caixa de alguém ou para criar contas em massa. */
@Component
class LimiteDeEnvios {

    /** Entre um código e outro. */
    static final Duration ESPERA = Duration.ofSeconds(60);
    static final int POR_EMAIL = 5;
    /** Folga para várias pessoas na mesma rede, como em uma faculdade. */
    static final int POR_REDE = 20;
    static final Duration PERIODO = Duration.ofHours(1);

    /**
     * O Gmail aceita 500 por dia e conta as últimas 24 horas. O contador daqui recomeça a cada 24 horas,
     * então o pior caso é o fim de um dia emendado com o começo do outro: 2 x (200 + 40) = 480.
     */
    static final int CODIGOS_POR_DIA = 200;
    static final int AVISOS_POR_DIA = 40;
    private static final Duration DIA = Duration.ofDays(1);

    private static final Pattern IPV6 = Pattern.compile("[0-9a-fA-F:.]*:[0-9a-fA-F:.]*");

    private final Contador contador;

    LimiteDeEnvios(Contador contador) {
        this.contador = contador;
    }

    /** O do site inteiro vem por último, para quem já passou do próprio limite não gastar o dos outros. */
    void contarCodigo(ParaQue para, String email, String endereco) {
        contador.contar("envio da rede " + rede(endereco), POR_REDE, PERIODO, false);
        contador.contar(espera(para, email), 1, ESPERA, false);
        contador.contar("envio " + para + " " + email, POR_EMAIL, PERIODO, false);
        try {
            contador.contar("envio de codigos", CODIGOS_POR_DIA, DIA, false);
        } catch (MuitasTentativasException e) {
            throw new SemCorreioException("O site já mandou todos os e-mails que pode por hoje. Tente de novo amanhã.");
        }
    }

    /** O e-mail não saiu, ou o código já foi usado: não há por que esperar para pedir outro. */
    void liberarEspera(ParaQue para, String email) {
        contador.zerar(espera(para, email));
    }

    void contarAviso(String email) {
        contador.contar("aviso " + email, POR_EMAIL, PERIODO, false);
        contador.contar("envio de avisos", AVISOS_POR_DIA, DIA, false);
    }

    private static String espera(ParaQue para, String email) {
        return "espera " + para + " " + email;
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

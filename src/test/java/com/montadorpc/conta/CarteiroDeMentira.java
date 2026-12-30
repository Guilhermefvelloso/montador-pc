package com.montadorpc.conta;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/** Guarda os e-mails em vez de mandar. Vale em todos os testes, porque fica no mesmo pacote do site. */
@Primary
@Component
public class CarteiroDeMentira implements Carteiro {

    private static final Pattern CODIGO = Pattern.compile("(?m)^ {4}(\\d{6})$");
    private static final List<Carta> ENTREGUES = new CopyOnWriteArrayList<>();

    static volatile boolean semVariaveis;
    static volatile boolean foraDoAr;

    @Override
    public boolean disponivel() {
        return !semVariaveis;
    }

    @Override
    public void entregar(Carta carta) {
        if (foraDoAr) {
            throw new SemCorreioException("Não deu para mandar o e-mail agora. Tente de novo em alguns minutos.");
        }
        ENTREGUES.add(carta);
    }

    static List<Carta> cartasPara(String email) {
        return ENTREGUES.stream().filter(c -> c.para().equals(email)).toList();
    }

    static Carta ultimaPara(String email) {
        return cartasPara(email).getLast();
    }

    /** O código da última carta, ou null se ela não trouxe nenhum. */
    public static String codigoPara(String email) {
        Matcher achado = CODIGO.matcher(ultimaPara(email).texto());
        return achado.find() ? achado.group(1) : null;
    }
}

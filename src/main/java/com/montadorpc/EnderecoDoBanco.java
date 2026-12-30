package com.montadorpc;

import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.boot.jdbc.autoconfigure.JdbcConnectionDetails;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.util.UriUtils;

/**
 * O Neon e a Vercel dão o banco em uma linha só, postgresql://usuario:senha@servidor/banco?opcoes.
 * O driver do Java não aceita esse formato: aqui ele vira o endereço jdbc, com usuário e senha à parte.
 */
@Configuration(proxyBeanMethods = false)
class EnderecoDoBanco {

    private static final Pattern UMA_LINHA =
            Pattern.compile("postgres(?:ql)?://(?:([^:@/]+)(?::([^@/]*))?@)?([^@/?]+/[^@/?]+)(\\?.*)?");

    @Bean
    JdbcConnectionDetails banco(DataSourceProperties propriedades) {
        return ler(propriedades.determineUrl(), propriedades.determineUsername(), propriedades.determinePassword());
    }

    /** O usuário e a senha que vierem dentro do endereço valem no lugar dos outros. */
    static JdbcConnectionDetails ler(String endereco, String usuario, String senha) {
        if (endereco.startsWith("jdbc:")) {
            return conexao(endereco, usuario, senha);
        }
        Matcher partes = UMA_LINHA.matcher(endereco.strip());
        if (!partes.matches()) {
            // Não repete o que recebeu: a senha iria parar no log
            throw new IllegalStateException("O endereço do banco precisa ser postgresql://usuario:senha@servidor/banco"
                    + " ou jdbc:postgresql://servidor/banco");
        }
        String opcoes = partes.group(4) == null ? "" : partes.group(4).replace("channel_binding=", "channelBinding=");
        return conexao("jdbc:postgresql://" + partes.group(3) + opcoes,
                partes.group(1) == null ? usuario : decodificar(partes.group(1)),
                partes.group(2) == null ? senha : decodificar(partes.group(2)));
    }

    /** No endereço, os sinais especiais da senha vêm trocados: a arroba, por exemplo, é %40. */
    private static String decodificar(String texto) {
        try {
            return UriUtils.decode(texto, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            return texto;
        }
    }

    private static JdbcConnectionDetails conexao(String url, String usuario, String senha) {
        return new JdbcConnectionDetails() {

            @Override
            public String getJdbcUrl() {
                return url;
            }

            @Override
            public String getUsername() {
                return usuario;
            }

            @Override
            public String getPassword() {
                return senha;
            }
        };
    }
}

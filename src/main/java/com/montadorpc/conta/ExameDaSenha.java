package com.montadorpc.conta;

import java.io.IOException;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.security.authentication.password.CompromisedPasswordChecker;
import org.springframework.security.web.authentication.password.HaveIBeenPwnedRestApiPasswordChecker;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Recusa a senha que alguém descobriria nas primeiras tentativas. Só vale para senha nova. */
@Component
class ExameDaSenha {

    private static final Logger LOG = LoggerFactory.getLogger(ExameDaSenha.class);

    private final CompromisedPasswordChecker vazadas;

    ExameDaSenha(CompromisedPasswordChecker vazadas) {
        this.vazadas = vazadas;
    }

    void conferir(String senha, String nome, String email) {
        String usuario = email.substring(0, email.lastIndexOf('@'));
        boolean pessoal = Stream.of(nome, nome.replaceAll("\\s", ""), email, usuario)
                .anyMatch(senha.strip()::equalsIgnoreCase);
        if (pessoal) {
            throw recusar("A senha não pode ser o seu nome nem o seu e-mail.");
        }
        if (vazadas.check(senha).isCompromised()) {
            throw recusar("Essa senha já apareceu em vazamentos de outros sites. Escolha outra.");
        }
    }

    private static CampoInvalidoException recusar(String motivo) {
        return new CampoInvalidoException(HttpStatus.BAD_REQUEST, "senha", motivo);
    }

    @Configuration
    static class SenhasVazadas {

        private static final Duration PACIENCIA = Duration.ofSeconds(2);

        /**
         * O serviço recebe só as 5 primeiras letras do resumo da senha, que servem para milhares de outras.
         * Fora do ar, o Spring deixa a senha passar, para o cadastro não travar por causa dele.
         */
        @Bean
        CompromisedPasswordChecker senhasVazadas() {
            var rede = new JdkClientHttpRequestFactory(HttpClient.newBuilder().connectTimeout(PACIENCIA).build());
            rede.setReadTimeout(PACIENCIA);
            var servico = new HaveIBeenPwnedRestApiPasswordChecker();
            servico.setRestClient(RestClient.builder().requestFactory(rede)
                    .baseUrl("https://api.pwnedpasswords.com/range/")
                    .requestInterceptor((pedido, corpo, seguir) -> {
                        try {
                            return seguir.execute(pedido, corpo);
                        } catch (IOException e) {
                            // o registro do Spring levaria o começo do resumo junto; ele está desligado
                            LOG.warn("O serviço de senhas vazadas não respondeu: {}", e.getClass().getSimpleName());
                            throw e;
                        }
                    }).build());
            return servico;
        }
    }
}

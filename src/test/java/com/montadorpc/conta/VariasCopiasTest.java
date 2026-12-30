package com.montadorpc.conta;

import static com.montadorpc.Navegador.SENHA;
import static com.montadorpc.Navegador.emailNovo;
import static org.assertj.core.api.Assertions.assertThat;

import com.montadorpc.MontadorPcApplication;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

/** O site como fica publicado: mais de uma cópia no ar, com o mesmo banco e um proxy na frente. */
class VariasCopiasTest {

    private static ConfigurableApplicationContext uma;
    private static ConfigurableApplicationContext outra;

    @BeforeAll
    static void ligarAsDuas() {
        uma = ligar();
        outra = ligar();
    }

    @AfterAll
    static void desligar() {
        uma.close();
        outra.close();
    }

    @Test
    void oLoginValeNasDuasEContinuaDepoisDeReiniciar() throws Exception {
        String email = emailNovo();
        NavegadorNaRede ana = new NavegadorNaRede();
        ana.encaminhadoDe = "203.0.113.1";

        assertThat(ana.cadastrar(porta(uma), email).statusCode()).isEqualTo(201);
        assertThat(ana.conta(porta(outra))).contains(email);

        outra.close();
        outra = ligar();
        assertThat(ana.conta(porta(outra))).contains(email);

        String sessao = ana.cookies.get(NavegadorNaRede.SESSAO);
        ana.pedir(porta(outra), "DELETE", "/api/sessao", null);
        ana.cookies.put(NavegadorNaRede.SESSAO, sessao);
        assertThat(ana.conta(porta(uma))).contains("\"conta\":null"); // quem sai em uma sai das duas
    }

    @Test
    void asSenhasErradasSomamNasDuas() throws Exception {
        NavegadorNaRede robo = new NavegadorNaRede();
        String email = emailNovo();
        for (int i = 0; i < LimiteDeTentativas.MAXIMO; i++) {
            assertThat(robo.entrar(porta(i % 2 == 0 ? uma : outra), email, "errada-" + i).statusCode()).isEqualTo(401);
        }
        assertThat(robo.entrar(porta(uma), email, SENHA).statusCode()).isEqualTo(429);
        assertThat(robo.entrar(porta(outra), email, SENHA).statusCode()).isEqualTo(429);
    }

    /** O proxy escreve o endereço real no fim do cabeçalho. O que a pessoa mandou, se sobrar, fica antes. */
    @Test
    void osCadastrosContamPeloEnderecoRealENaoPeloInventado() throws Exception {
        NavegadorNaRede robo = new NavegadorNaRede();
        for (int i = 0; i < LimiteDeCadastros.MAXIMO; i++) {
            robo.encaminhadoDe = "198.51.100." + i + ", 203.0.113.7";
            assertThat(robo.cadastrar(porta(i % 2 == 0 ? uma : outra), emailNovo()).statusCode()).isEqualTo(201);
        }
        robo.encaminhadoDe = "198.51.100.200, 203.0.113.7";
        assertThat(robo.cadastrar(porta(uma), emailNovo()).statusCode()).isEqualTo(429);

        robo.encaminhadoDe = "203.0.113.8";
        assertThat(robo.cadastrar(porta(uma), emailNovo()).statusCode()).isEqualTo(201);
    }

    /** Com nome próprio, o banco em memória é só destas cópias: desligá-las não atrapalha os outros testes. */
    private static ConfigurableApplicationContext ligar() {
        return new SpringApplicationBuilder(MontadorPcApplication.class).run("--server.port=0",
                "--spring.application.name=varias-copias", "--CABECALHOS_DO_PROXY=native");
    }

    private static int porta(ConfigurableApplicationContext copia) {
        return copia.getEnvironment().getRequiredProperty("local.server.port", Integer.class);
    }
}

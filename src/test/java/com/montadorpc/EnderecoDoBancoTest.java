package com.montadorpc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EnderecoDoBancoTest {

    @ParameterizedTest
    @ValueSource(strings = {"postgresql", "postgres"})
    void oEnderecoEmUmaLinhaViraJdbc(String inicio) {
        var banco = EnderecoDoBanco.ler(inicio
                + "://ana:s%40nha+1@banco.exemplo.com:5432/montador?sslmode=require&channel_binding=require", "x", "y");

        assertThat(banco.getJdbcUrl())
                .isEqualTo("jdbc:postgresql://banco.exemplo.com:5432/montador?sslmode=require&channelBinding=require");
        assertThat(banco.getUsername()).isEqualTo("ana");
        assertThat(banco.getPassword()).isEqualTo("s@nha+1");
    }

    @Test
    void oEnderecoJdbcFicaComoEsta() {
        var banco = EnderecoDoBanco.ler("jdbc:postgresql://localhost:5433/montador", "ana", "segredo");

        assertThat(banco.getJdbcUrl()).isEqualTo("jdbc:postgresql://localhost:5433/montador");
        assertThat(banco.getUsername()).isEqualTo("ana");
        assertThat(banco.getPassword()).isEqualTo("segredo");
    }

    @Test
    void semUsuarioNoEnderecoValemAsOutrasVariaveis() {
        var banco = EnderecoDoBanco.ler(" postgresql://banco.exemplo.com/montador\n", "ana", "segredo");

        assertThat(banco.getJdbcUrl()).isEqualTo("jdbc:postgresql://banco.exemplo.com/montador");
        assertThat(banco.getUsername()).isEqualTo("ana");
        assertThat(banco.getPassword()).isEqualTo("segredo");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "psql 'postgresql://ana:segredo@banco.exemplo.com/montador'",
            "postgresql://ana:segredo@banco.exemplo.com",
            "mysql://ana:segredo@banco.exemplo.com/montador",
            ""})
    void oErroNaoRepeteASenha(String endereco) {
        assertThatIllegalStateException().isThrownBy(() -> EnderecoDoBanco.ler(endereco, "ana", "segredo"))
                .withMessageContaining("postgresql://usuario:senha@servidor/banco")
                .withMessageNotContaining("segredo")
                .withNoCause();
    }
}

package com.montadorpc.conta;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.configuration.FluentConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;

/** A V11 em um banco que já tem contas e montagens, como o do site publicado. */
@SpringBootTest
@AutoConfigureMockMvc // o mesmo site dos outros testes, para não ligar mais um
class ContasDeAntesDosCodigosTest {

    private static final String ESQUEMA = "banco_antigo";

    @Autowired
    private DataSource conexoes;

    @Autowired
    private JdbcTemplate banco;

    @Test
    void aMigracaoNaoMexeNoQueAPessoaTinha() {
        FluentConfiguration antigo = Flyway.configure().dataSource(conexoes).schemas(ESQUEMA).cleanDisabled(false);
        antigo.load().clean();
        antigo.target("10").load().migrate();
        banco.update("""
                insert into "banco_antigo".usuarios (id, nome, email, senha_hash, criado_em)
                values (900, 'Ana', 'ana@antiga.com', 'hash-antigo', current_timestamp)""");
        banco.update("""
                insert into "banco_antigo".montagens_salvas (usuario_id, nome, kits, processador, criada_em, atualizada_em)
                values (900, 'PC da sala', 2, 'ryzen-5-7600', current_timestamp, current_timestamp)""");
        List<Map<String, Object>> contas = ver("select id, nome, email, senha_hash, criado_em from \"banco_antigo\".usuarios");
        List<Map<String, Object>> montagens = ver("select * from \"banco_antigo\".montagens_salvas");

        assertThat(antigo.target("11").load().migrate().migrationsExecuted).isEqualTo(1);

        assertThat(ver("select id, nome, email, senha_hash, criado_em from \"banco_antigo\".usuarios")).isEqualTo(contas);
        assertThat(ver("select * from \"banco_antigo\".montagens_salvas")).isEqualTo(montagens);
        assertThat(banco.queryForObject("select count(*) from \"banco_antigo\".usuarios where email_confirmado_em is null",
                Integer.class)).isEqualTo(1);
        antigo.load().clean();
    }

    private List<Map<String, Object>> ver(String consulta) {
        return banco.queryForList(consulta);
    }
}

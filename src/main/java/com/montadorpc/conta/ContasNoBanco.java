package com.montadorpc.conta;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/**
 * Tudo o que grava em uma conta. É SQL direto porque, quando um e-mail se repete,
 * o Hibernate escreveria o e-mail inteiro no registro do servidor.
 */
@Repository
class ContasNoBanco {

    private final JdbcClient banco;
    private final Clock relogio;

    ContasNoBanco(JdbcClient banco, Clock relogio) {
        this.banco = banco;
        this.relogio = relogio;
    }

    /** O e-mail já chega confirmado: só se cria conta com o código certo. */
    void criar(String nome, String email, String senhaHash) throws DuplicateKeyException {
        banco.sql("""
                        insert into usuarios (nome, email, senha_hash, criado_em, email_confirmado_em)
                        values (:nome, :email, :senhaHash, :agora, :agora)""")
                .param("nome", nome).param("email", email).param("senhaHash", senhaHash).param("agora", agora())
                .update();
    }

    void confirmarEmail(Long id) {
        banco.sql("update usuarios set email_confirmado_em = coalesce(email_confirmado_em, :agora) where id = :id")
                .param("agora", agora()).param("id", id).update();
    }

    void trocarSenha(Long id, String senhaHash) {
        banco.sql("update usuarios set senha_hash = :senhaHash where id = :id")
                .param("senhaHash", senhaHash).param("id", id).update();
    }

    void trocarNome(Long id, String nome) {
        banco.sql("update usuarios set nome = :nome where id = :id").param("nome", nome).param("id", id).update();
    }

    /** O e-mail novo também já chega confirmado pelo código. */
    void trocarEmail(Long id, String email) throws DuplicateKeyException {
        banco.sql("update usuarios set email = :email, email_confirmado_em = :agora where id = :id")
                .param("email", email).param("agora", agora()).param("id", id).update();
    }

    private OffsetDateTime agora() {
        return relogio.instant().atOffset(ZoneOffset.UTC);
    }
}

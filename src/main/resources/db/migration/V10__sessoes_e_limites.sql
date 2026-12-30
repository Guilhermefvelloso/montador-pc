-- O que ficava só na memória. Com o site publicado, várias cópias dele podem estar no ar,
-- e cada uma desliga quando ninguém usa: o login e os limites precisam valer para todas.

-- As duas tabelas do Spring Session, como a documentação dele pede. A diferença é o tamanho
-- de principal_name: aqui o nome da pessoa na sessão é o e-mail, que pode ter 254 letras.
CREATE TABLE spring_session (
    primary_id            CHAR(36)     NOT NULL PRIMARY KEY,
    session_id            CHAR(36)     NOT NULL,
    creation_time         BIGINT       NOT NULL,
    last_access_time      BIGINT       NOT NULL,
    max_inactive_interval INTEGER      NOT NULL,
    expiry_time           BIGINT       NOT NULL,
    principal_name        VARCHAR(254)
);

CREATE UNIQUE INDEX spring_session_ix1 ON spring_session (session_id);
CREATE INDEX spring_session_ix2 ON spring_session (expiry_time);
CREATE INDEX spring_session_ix3 ON spring_session (principal_name);

CREATE TABLE spring_session_attributes (
    session_primary_id CHAR(36)     NOT NULL REFERENCES spring_session (primary_id) ON DELETE CASCADE,
    attribute_name     VARCHAR(200) NOT NULL,
    attribute_bytes    BYTEA        NOT NULL,
    PRIMARY KEY (session_primary_id, attribute_name)
);

-- Senhas erradas por e-mail e contas criadas por endereço de internet. A chave é um resumo
-- (SHA-256): nem o e-mail digitado nem o endereço da pessoa ficam guardados.
CREATE TABLE limites (
    chave CHAR(64)                 NOT NULL PRIMARY KEY,
    vezes INTEGER                  NOT NULL,
    ate   TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX limites_ate ON limites (ate);

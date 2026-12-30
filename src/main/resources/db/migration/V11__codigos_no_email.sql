-- A conta só vale depois de a pessoa provar que o e-mail é dela, com um código.

-- Vazio é conta antiga, de antes dos códigos: ela continua com as montagens e confirma no próximo login.
ALTER TABLE usuarios ADD COLUMN email_confirmado_em TIMESTAMP WITH TIME ZONE;

-- Um código em andamento. O id fica na sessão do navegador que pediu, e só ele pode usar.
CREATE TABLE codigos (
    id         CHAR(36)                 NOT NULL PRIMARY KEY,
    para       VARCHAR(10)              NOT NULL CHECK (para IN ('CADASTRO', 'LOGIN', 'SENHA', 'EMAIL')),
    email      VARCHAR(254)             NOT NULL,
    -- só no cadastro: a conta ainda não existe, e a senha já chega aqui em BCrypt
    nome       VARCHAR(80),
    senha_hash VARCHAR(100),
    -- só quando já existe uma conta
    usuario_id BIGINT REFERENCES usuarios (id) ON DELETE CASCADE,
    -- HMAC com a chave do site. Um resumo comum de 6 números se descobre testando todos
    resumo     CHAR(64)                 NOT NULL,
    erros      INTEGER                  NOT NULL,
    enviado_em TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX codigos_enviado_em ON codigos (enviado_em);
CREATE INDEX codigos_usuario ON codigos (usuario_id);

package com.montadorpc.conta;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

/** Só para senha nova: pelo menos 12 caracteres e no máximo 72 bytes, porque o BCrypt ignora o que passa disso. */
@Documented
@Constraint(validatedBy = SenhaValida.Validador.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@interface SenhaValida {

    int MINIMO_DE_CARACTERES = 12;
    int MAXIMO_DE_BYTES = 72;

    String message() default "A senha precisa ter pelo menos 12 caracteres.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validador implements ConstraintValidator<SenhaValida, String> {

        @Override
        public boolean isValid(String senha, ConstraintValidatorContext contexto) {
            if (senha == null || senha.codePointCount(0, senha.length()) < MINIMO_DE_CARACTERES) {
                return false;
            }
            if (senha.getBytes(UTF_8).length <= MAXIMO_DE_BYTES) {
                return true;
            }
            contexto.disableDefaultConstraintViolation();
            contexto.buildConstraintViolationWithTemplate(
                    "A senha é longa demais. Cabem 72 letras, e cada acento ou emoji ocupa mais de um lugar.")
                    .addConstraintViolation();
            return false;
        }
    }
}

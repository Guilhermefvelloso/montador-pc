package com.montadorpc.conta;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.ReportAsSingleViolation;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Só o formato, e sem acento, que o servidor de e-mail não entrega. Se a caixa existe, quem prova é o código. */
@Documented
@NotNull
@Size(max = 254)
@Email(regexp = "[!-?A-~]+@[!-?A-~]+\\.[!-?A-~]+")
@ReportAsSingleViolation
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@interface EmailValido {

    String message() default "Informe um e-mail válido, como nome@exemplo.com.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

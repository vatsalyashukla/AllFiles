package com.epam.codevalservice.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = ScoringIntegrityValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidScoringIntegrity {

    String message() default "Scoring rule integrity constraint violated";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}

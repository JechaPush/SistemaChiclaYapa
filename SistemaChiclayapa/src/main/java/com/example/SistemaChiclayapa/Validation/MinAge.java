package com.example.SistemaChiclayapa.Validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/** Validador Personalizado edad mínima */
@Target({FIELD})
@Retention(RUNTIME)
@Constraint(validatedBy = MinAgeValidator.class)
@Documented
public @interface MinAge {
    String message() default "Debes tener al menos {value} años";
    
    int value() default 18; 
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
}

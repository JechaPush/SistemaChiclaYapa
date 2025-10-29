package com.example.SistemaChiclayapa.Validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * Validación personalizada para RUC peruano.
 * 
 * Reglas:
 * - Debe tener exactamente 11 dígitos
 * - Debe comenzar con "10" (Personas Jurídicas), "15" (Públicas), o "20" (Empresas)
 * 
 * Uso:
 * @ValidRUC
 * private String ruc;
 */
@Target({FIELD})
@Retention(RUNTIME)
@Constraint(validatedBy = ValidRUCValidator.class)
@Documented
public @interface ValidRUC {
    String message() default "RUC inválido. Debe tener 11 dígitos y comenzar con 10, 15 o 20";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
}

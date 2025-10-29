package com.example.SistemaChiclayapa.Validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

/**
 * Validación personalizada para formato de teléfono peruano.
 * Valida números de celular (9 dígitos) o fijos (7-8 dígitos).
 * 
 * Formatos válidos:
 * - 999999999 (celular, 9 dígitos)
 * - 01 1234567 (fijo Lima, con código de área)
 * - +51 999999999 (con código de país)
 * 
 * Uso:
 * @ValidPhone
 * private String phone;
 */
@Target({FIELD})
@Retention(RUNTIME)
@Constraint(validatedBy = ValidPhoneValidator.class)
@Documented
public @interface ValidPhone {
    String message() default "Formato de teléfono inválido. Use: 999999999 o +51999999999";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
}

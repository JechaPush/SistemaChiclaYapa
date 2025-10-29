package com.example.SistemaChiclayapa.Validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Implementación del validador de RUC peruano.
 * 
 * Valida que el RUC:
 * - Tenga exactamente 11 dígitos numéricos
 * - Comience con "10" (Personas Jurídicas), "15" (Entidades Públicas), o "20" (Empresas)
 * 
 * Nota: Esta validación es básica. Para validación completa incluiría
 * verificación del dígito verificador usando el algoritmo módulo 11.
 */
public class ValidRUCValidator implements ConstraintValidator<ValidRUC, String> {

    @Override
    public void initialize(ValidRUC constraintAnnotation) {
        // No se necesita inicialización
    }

    @Override
    public boolean isValid(String ruc, ConstraintValidatorContext context) {
        // Permitir valores nulos (usar @NotNull/@NotBlank para requerir valor)
        if (ruc == null || ruc.isEmpty()) {
            return true;
        }

        // Verificar que tenga exactamente 11 dígitos
        if (!ruc.matches("^\\d{11}$")) {
            return false;
        }

        // Verificar que comience con 10, 15 o 20
        String prefix = ruc.substring(0, 2);
        return prefix.equals("10") || prefix.equals("15") || prefix.equals("20");
    }
}

package com.example.SistemaChiclayapa.Validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

/**
 * Validador personalizado para @StrongPassword.
 * Verifica que la contraseña cumpla con criterios de seguridad.
 */
public class StrongPasswordValidator implements ConstraintValidator<StrongPassword, String> {

    // Patrones para validar cada criterio
    private static final Pattern UPPERCASE_PATTERN = Pattern.compile(".*[A-Z].*");
    private static final Pattern LOWERCASE_PATTERN = Pattern.compile(".*[a-z].*");
    private static final Pattern DIGIT_PATTERN = Pattern.compile(".*\\d.*");
    private static final Pattern SPECIAL_CHAR_PATTERN = Pattern.compile(".*[@$!%*?&#].*");
    private static final int MIN_LENGTH = 8;

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        // Si la contraseña es null o vacía, consideramos válido 
        // (otras anotaciones como @NotBlank manejan esto)
        if (password == null || password.isEmpty()) {
            return true;
        }

        // Validar longitud mínima
        if (password.length() < MIN_LENGTH) {
            return false;
        }

        // Validar que contenga al menos una mayúscula
        if (!UPPERCASE_PATTERN.matcher(password).matches()) {
            return false;
        }

        // Validar que contenga al menos una minúscula
        if (!LOWERCASE_PATTERN.matcher(password).matches()) {
            return false;
        }

        // Validar que contenga al menos un número
        if (!DIGIT_PATTERN.matcher(password).matches()) {
            return false;
        }

        // Validar que contenga al menos un carácter especial
        if (!SPECIAL_CHAR_PATTERN.matcher(password).matches()) {
            return false;
        }

        return true;
    }
}

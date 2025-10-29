package com.example.SistemaChiclayapa.Validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

/*Validacion numero de telefono*/
public class ValidPhoneValidator implements ConstraintValidator<ValidPhone, String> {

    
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^(\\+51)?\\s?[9]\\d{8}$|^0[1-9]\\d{6,7}$"
    );

    @Override
    public boolean isValid(String phone, ConstraintValidatorContext context) {

        if (phone == null || phone.isEmpty()) {
            return true;
        }

        String cleanPhone = phone.replaceAll("\\s", "");
        
        return PHONE_PATTERN.matcher(cleanPhone).matches();
    }
}

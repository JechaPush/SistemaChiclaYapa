package com.example.SistemaChiclayapa.Validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.LocalDate;
import java.time.Period;

/** Validador personalizado para minAge */
public class MinAgeValidator implements ConstraintValidator<MinAge, LocalDate> {

    private int minAge;

    @Override
    public void initialize(MinAge constraintAnnotation) {
        this.minAge = constraintAnnotation.value();
    }

    @Override
    public boolean isValid(LocalDate birthdate, ConstraintValidatorContext context) {
       
        if (birthdate == null) {
            return true;
        }
        
        LocalDate today = LocalDate.now();
        int age = Period.between(birthdate, today).getYears();
        
        // Validar que la edad sea mayor o igual a la edad mínima
        return age >= minAge;
    }
}

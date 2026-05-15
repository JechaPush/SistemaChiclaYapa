package com.example.SistemaChiclayapa.Validation;

import com.example.SistemaChiclayapa.Model.Restaurant;
import org.springframework.stereotype.Component;

@Component
public class RestaurantValidator {

    /**
     * Valida que el restaurante tenga datos requeridos
     */
    public boolean validateRestaurant(Restaurant restaurant) {
        return validateName(restaurant.getName()) &&
               validatePhone(restaurant.getPhone()) &&
               validateEmail(restaurant.getEmail()) &&
               validateAddress(restaurant.getAddress());
    }

    /**
     * Valida que el nombre no sea nulo o vacío
     */
    public boolean validateName(String name) {
        return name != null && !name.trim().isEmpty() && name.length() >= 3;
    }

    /**
     * Valida que el teléfono tenga formato correcto
     */
    public boolean validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        // Acepta números y guiones, mínimo 7 dígitos
        return phone.replaceAll("[^0-9]", "").length() >= 7;
    }

    /**
     * Valida que el email tenga formato correcto
     */
    public boolean validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        String emailPattern = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email.matches(emailPattern);
    }

    /**
     * Valida que la dirección no sea nula o vacía
     */
    public boolean validateAddress(String address) {
        return address != null && !address.trim().isEmpty() && address.length() >= 5;
    }

    /**
     * Obtiene mensaje de error específico
     */
    public String getErrorMessage(Restaurant restaurant) {
        if (!validateName(restaurant.getName())) {
            return "El nombre del restaurante debe tener al menos 3 caracteres";
        }
        if (!validatePhone(restaurant.getPhone())) {
            return "El teléfono debe contener al menos 7 dígitos";
        }
        if (!validateEmail(restaurant.getEmail())) {
            return "El email no tiene un formato válido";
        }
        if (!validateAddress(restaurant.getAddress())) {
            return "La dirección debe tener al menos 5 caracteres";
        }
        return "Todos los datos son válidos";
    }
}

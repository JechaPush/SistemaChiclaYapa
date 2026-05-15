package com.example.SistemaChiclayapa.Validation;

import com.example.SistemaChiclayapa.Model.Restaurant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RestaurantValidatorTest {

    private RestaurantValidator validator;
    private Restaurant restaurant;

    @BeforeEach
    void setUp() {
        validator = new RestaurantValidator();
        restaurant = new Restaurant();
    }

    @Test
    void testValidRestaurant() {
        restaurant.setName("Comida Criolla");
        restaurant.setPhone("+502 7654-3210");
        restaurant.setEmail("criolla@restaurant.com");
        restaurant.setAddress("Calle Principal 123");

        assertTrue(validator.validateRestaurant(restaurant));
    }

    @Test
    void testInvalidName() {
        restaurant.setName("La");
        restaurant.setPhone("+502 7654-3210");
        restaurant.setEmail("criolla@restaurant.com");
        restaurant.setAddress("Calle Principal 123");

        assertFalse(validator.validateName(restaurant.getName()));
    }

    @Test
    void testInvalidEmail() {
        restaurant.setEmail("email-invalido");
        assertFalse(validator.validateEmail(restaurant.getEmail()));
    }

    @Test
    void testInvalidPhone() {
        restaurant.setPhone("123");
        assertFalse(validator.validatePhone(restaurant.getPhone()));
    }

    @Test
    void testErrorMessage() {
        restaurant.setName("In");
        restaurant.setPhone("123");
        restaurant.setEmail("invalido");
        restaurant.setAddress("Dir");

        String error = validator.getErrorMessage(restaurant);
        assertTrue(error.contains("3 caracteres"));
    }
}

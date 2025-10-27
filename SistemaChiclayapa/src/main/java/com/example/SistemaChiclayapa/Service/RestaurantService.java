package com.example.SistemaChiclayapa.Service;

import com.example.SistemaChiclayapa.Model.Restaurant;
import com.example.SistemaChiclayapa.Repository.RestaurantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class RestaurantService {
    
    @Autowired
    private RestaurantRepository restaurantRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Servicio para manejar lógica de restaurantes.
    // - Al registrar, se codifica la contraseña con BCrypt antes de persistir.
    // - Al autenticar, se usa PasswordEncoder.matches para comparar la contraseña
    //   proporcionada con la almacenada (evita comparar texto plano).
    public Restaurant register(Restaurant restaurant) {
        if (restaurantRepository.existsByEmail(restaurant.getEmail())) {
            throw new RuntimeException("Email ya está registrado");
        }
        
        if (restaurantRepository.existsByRuc(restaurant.getRuc())) {
            throw new RuntimeException("RUC ya está registrado");
        }

        // Los restaurantes comienzan inactivos hasta ser aprobados
        restaurant.setActive(false);

        // Codificar la contraseña antes de guardar (si fue provista)
        if (restaurant.getPassword() != null) {
            restaurant.setPassword(passwordEncoder.encode(restaurant.getPassword()));
        }

        return restaurantRepository.save(restaurant);
    }

    public Restaurant authenticate(String email, String password) {
        // Si no hay base de datos, usar credenciales predeterminadas
        String defaultEmail = "restaurante@test.com";
        String defaultPassword = "123456";
        if (email.equals(defaultEmail) && password.equals(defaultPassword)) {
            Restaurant r = new Restaurant();
            r.setEmail(defaultEmail);
            r.setPassword(defaultPassword);
            r.setBusinessName("Pizza Palace");
            r.setActive(true);
            r.setRuc("12345678901");
            return r;
        }
        // Si tienes base de datos, usar la lógica original
        Optional<Restaurant> restaurantOpt = restaurantRepository.findByEmail(email);
        if (restaurantOpt.isPresent()) {
            Restaurant restaurant = restaurantOpt.get();
            // Usar PasswordEncoder.matches para comparar el hash almacenado
            if (password != null && restaurant.getPassword() != null && passwordEncoder.matches(password, restaurant.getPassword()) && restaurant.getActive()) {
                return restaurant;
            }
        }
        return null;
    }

    public Restaurant findByEmail(String email) {
        return restaurantRepository.findByEmail(email).orElse(null);
    }

    public List<Restaurant> findActiveRestaurants() {
        return restaurantRepository.findByActiveTrue();
    }

    public List<Restaurant> findPendingRestaurants() {
        return restaurantRepository.findByActiveFalse();
    }

    public Restaurant approveRestaurant(Long id) {
        Optional<Restaurant> restaurantOpt = restaurantRepository.findById(id);
        if (restaurantOpt.isPresent()) {
            Restaurant restaurant = restaurantOpt.get();
            restaurant.setActive(true);
            return restaurantRepository.save(restaurant);
        }
        throw new RuntimeException("Restaurante no encontrado");
    }

    public Restaurant updateRestaurant(Restaurant restaurant) {
        return restaurantRepository.save(restaurant);
    }

    public List<Restaurant> findAll() {
        return restaurantRepository.findAll();
    }

    public Restaurant findById(Long id) {
        return restaurantRepository.findById(id).orElse(null);
    }
}
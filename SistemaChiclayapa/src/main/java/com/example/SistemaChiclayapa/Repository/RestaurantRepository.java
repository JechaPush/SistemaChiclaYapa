package com.example.SistemaChiclayapa.Repository;

import com.example.SistemaChiclayapa.Model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {
    Optional<Restaurant> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByRuc(String ruc);
    List<Restaurant> findByActiveTrue();
    List<Restaurant> findByCategory(String category);
    List<Restaurant> findByActiveFalse(); // Para restaurantes pendientes de aprobación
}
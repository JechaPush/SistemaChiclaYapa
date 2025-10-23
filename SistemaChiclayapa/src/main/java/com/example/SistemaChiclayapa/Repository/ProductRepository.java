package com.example.SistemaChiclayapa.Repository;

import com.example.SistemaChiclayapa.Model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByCategory(String category);
    List<Product> findByAvailableTrue();
    List<Product> findBySalePriceLessThanEqual(BigDecimal maxPrice);
    List<Product> findByCategoryAndAvailableTrue(String category);
}
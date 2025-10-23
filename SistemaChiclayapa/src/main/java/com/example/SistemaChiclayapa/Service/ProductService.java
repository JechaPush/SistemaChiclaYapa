package com.example.SistemaChiclayapa.Service;

import com.example.SistemaChiclayapa.Model.Product;
import com.example.SistemaChiclayapa.Repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.*;

@Service
public class ProductService {
    
    @Autowired
    private ProductRepository productRepository;

    @PostConstruct
    public void initSampleData() {
        if (productRepository.count() == 0) {
            List<Product> sampleProducts = Arrays.asList(
                new Product("Pollo a la Brasa + Papas", "Pollería El Dorado", "polleria", 
                    "Delicioso pollo a la brasa con papas fritas y ensalada criolla", 
                    new BigDecimal("25.00"), new BigDecimal("18.00"), 
                    "/img/PolloALaBrasa.jpg", 28),
                new Product("Ceviche Mixto", "Cevichería La Chalaca", "cevicheria", 
                    "Ceviche fresco con pescado, camarones y pulpo", 
                    new BigDecimal("30.00"), new BigDecimal("22.00"), 
                    "/img/CevicheMixto.jpg", 27),
                new Product("Arroz con Pollo", "Comedor Tradicional", "criolla", 
                    "Tradicional arroz con pollo peruano con ají amarillo", 
                    new BigDecimal("16.00"), new BigDecimal("12.00"), 
                    "/img/ArrozConPollo.jpg", 25),
                new Product("Chaufa de Pollo", "Chifa Wong", "china", 
                    "Arroz chaufa con pollo al wok y verduras frescas", 
                    new BigDecimal("18.00"), new BigDecimal("14.00"), 
                    "/img/ChaufaDePollo.jpg", 22),
                new Product("Tres Leches", "Pastelería Dulce María", "postres", 
                    "Delicioso postre tres leches con canela", 
                    new BigDecimal("8.00"), new BigDecimal("6.00"), 
                    "/img/TortaTresLeches.jpg", 25),
                new Product("Chicha Morada", "Bebidas Naturales", "bebidas", 
                    "Refrescante chicha morada natural con frutas", 
                    new BigDecimal("5.00"), new BigDecimal("3.50"), 
                    "/img/ChichaMorada.webp", 30),
                new Product("Anticuchos", "Anticuchería La Tía", "criolla", 
                    "Anticuchos de corazón con papa dorada y ají", 
                    new BigDecimal("20.00"), new BigDecimal("15.00"), 
                    "/img/Anticuchos.jpg", 25),
                new Product("Tiradito de Pescado", "Cevichería Mar y Tierra", "cevicheria", 
                    "Tiradito fresco con ají amarillo y leche de tigre", 
                    new BigDecimal("24.00"), new BigDecimal("18.00"), 
                    "/img/TiradoDePescado.jpg", 25)
            );

            productRepository.saveAll(sampleProducts);
        }
    }

    public List<Product> findAll() {
        return productRepository.findByAvailableTrue();
    }

    public Product findById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    public List<Product> findByCategory(String category) {
        if (category == null || category.isEmpty()) {
            return findAll();
        }
        return productRepository.findByCategoryAndAvailableTrue(category);
    }

    public List<Product> findByPriceRange(BigDecimal maxPrice) {
        if (maxPrice == null) {
            return findAll();
        }
        return productRepository.findBySalePriceLessThanEqual(maxPrice);
    }

    public List<Product> findByCategoryAndPrice(String category, BigDecimal maxPrice) {
        List<Product> products = findAll();
        
        if (category != null && !category.isEmpty()) {
            products = products.stream()
                    .filter(p -> p.getCategory().equals(category))
                    .toList();
        }
        
        if (maxPrice != null) {
            products = products.stream()
                    .filter(p -> p.getSalePrice().compareTo(maxPrice) <= 0)
                    .toList();
        }
        
        return products;
    }

    public Map<String, String> getCategories() {
        Map<String, String> categories = new LinkedHashMap<>();
        categories.put("polleria", "Pollería");
        categories.put("cevicheria", "Cevichería");
        categories.put("criolla", "Comida Criolla");
        categories.put("china", "Chifa");
        categories.put("postres", "Postres");
        categories.put("bebidas", "Bebidas");
        return categories;
    }
    
    public void createTestProducts() {
        // El método @PostConstruct ya inicializa los productos
        // Solo verificamos que existan
        if (productRepository.count() == 0) {
            initSampleData();
        }
        System.out.println("Productos en base de datos: " + productRepository.count());
    }
}
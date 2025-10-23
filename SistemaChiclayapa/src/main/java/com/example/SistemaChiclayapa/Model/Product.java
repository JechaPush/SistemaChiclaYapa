package com.example.SistemaChiclayapa.Model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
    private String restaurant;
    
    @Column(nullable = false)
    private String category;
    
    @Column(length = 500)
    private String description;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal originalPrice;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal salePrice;
    
    private String image;
    private Integer discount;
    private Boolean available = true;

    // Constructors
    public Product() {}

    public Product(String name, String restaurant, String category, String description, 
                   BigDecimal originalPrice, BigDecimal salePrice, String image, Integer discount) {
        this.name = name;
        this.restaurant = restaurant;
        this.category = category;
        this.description = description;
        this.originalPrice = originalPrice;
        this.salePrice = salePrice;
        this.image = image;
        this.discount = discount;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRestaurant() { return restaurant; }
    public void setRestaurant(String restaurant) { this.restaurant = restaurant; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(BigDecimal originalPrice) { this.originalPrice = originalPrice; }

    public BigDecimal getSalePrice() { return salePrice; }
    public void setSalePrice(BigDecimal salePrice) { this.salePrice = salePrice; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public Integer getDiscount() { return discount; }
    public void setDiscount(Integer discount) { this.discount = discount; }

    public Boolean getAvailable() { return available; }
    public void setAvailable(Boolean available) { this.available = available; }
}
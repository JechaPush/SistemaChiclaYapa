package com.example.SistemaChiclayapa.Model;

import java.math.BigDecimal;

public class CartItem {
    private Long productId;
    private String productName;
    private String restaurant;
    private Integer quantity;
    private BigDecimal price;
    private String image;

    // Constructors
    public CartItem() {}

    public CartItem(Long productId, String productName, String restaurant, Integer quantity, BigDecimal price, String image) {
        this.productId = productId;
        this.productName = productName;
        this.restaurant = restaurant;
        this.quantity = quantity;
        this.price = price;
        this.image = image;
    }

    // Getters and Setters
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getRestaurant() { return restaurant; }
    public void setRestaurant(String restaurant) { this.restaurant = restaurant; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public BigDecimal getSubtotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}
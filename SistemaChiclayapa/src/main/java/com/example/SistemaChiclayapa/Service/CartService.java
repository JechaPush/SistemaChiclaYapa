package com.example.SistemaChiclayapa.Service;

import com.example.SistemaChiclayapa.Model.CartItem;
import com.example.SistemaChiclayapa.Model.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.*;

@Service
public class CartService {

    @Autowired
    private ProductService productService;

    private static final String CART_SESSION_KEY = "cart";

    public List<CartItem> getCartItems(HttpSession session) {
        @SuppressWarnings("unchecked")
        List<CartItem> cart = (List<CartItem>) session.getAttribute(CART_SESSION_KEY);
        return cart != null ? cart : new ArrayList<>();
    }

    public void addToCart(HttpSession session, Long productId) {
        Product product = productService.findById(productId);
        if (product == null) return;

        List<CartItem> cart = getCartItems(session);
        
        // Buscar si el producto ya está en el carrito
        Optional<CartItem> existingItem = cart.stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst();

        if (existingItem.isPresent()) {
            // Incrementar cantidad
            existingItem.get().setQuantity(existingItem.get().getQuantity() + 1);
        } else {
            // Agregar nuevo item
            CartItem newItem = new CartItem(
                product.getId(),
                product.getName(),
                product.getRestaurant(),
                1,
                product.getSalePrice(),
                product.getImage()
            );
            cart.add(newItem);
        }

        session.setAttribute(CART_SESSION_KEY, cart);
    }

    public void removeFromCart(HttpSession session, Long productId) {
        List<CartItem> cart = getCartItems(session);
        cart.removeIf(item -> item.getProductId().equals(productId));
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    public void updateQuantity(HttpSession session, Long productId, Integer quantity) {
        List<CartItem> cart = getCartItems(session);
        
        if (quantity <= 0) {
            removeFromCart(session, productId);
            return;
        }

        cart.stream()
                .filter(item -> item.getProductId().equals(productId))
                .findFirst()
                .ifPresent(item -> item.setQuantity(quantity));

        session.setAttribute(CART_SESSION_KEY, cart);
    }

    public void clearCart(HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);
    }

    public BigDecimal getCartTotal(HttpSession session) {
        List<CartItem> cart = getCartItems(session);
        return cart.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public int getCartItemCount(HttpSession session) {
        List<CartItem> cart = getCartItems(session);
        return cart.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();
    }
}
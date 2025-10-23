package com.example.SistemaChiclayapa.Service;

import com.example.SistemaChiclayapa.Model.*;
import com.example.SistemaChiclayapa.Repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    @Autowired
    private UserService userService;

    @PostConstruct
    public void initSampleData() {
        if (orderRepository.count() == 0) {
            // Obtener el usuario de muestra para crear órdenes
            User sampleUser = userService.findByEmail("daniela@foodix.com");
            
            if (sampleUser != null) {
                Order order1 = new Order(sampleUser, new BigDecimal("36.00"), "efectivo");
                order1.setOrderDate(LocalDateTime.now().minusDays(3));
                order1.setStatus(Order.OrderStatus.COMPLETADO);
                orderRepository.save(order1);

                Order order2 = new Order(sampleUser, new BigDecimal("26.00"), "tarjeta");
                order2.setOrderDate(LocalDateTime.now().minusDays(7));
                order2.setStatus(Order.OrderStatus.COMPLETADO);
                orderRepository.save(order2);
            }
        }
    }

    public Order createOrder(HttpSession session, User user, String paymentMethod) {
        List<CartItem> cartItems = cartService.getCartItems(session);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("El carrito está vacío");
        }

        Order order = new Order(user, cartService.getCartTotal(session), paymentMethod);

        // Crear items de la orden
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            Product product = productService.findById(cartItem.getProductId());
            if (product != null) {
                OrderItem orderItem = new OrderItem(order, product, cartItem.getQuantity(), cartItem.getPrice());
                orderItems.add(orderItem);
            }
        }
        order.setItems(orderItems);

        Order savedOrder = orderRepository.save(order);
        
        // Limpiar carrito
        cartService.clearCart(session);
        
        return savedOrder;
    }

    public List<Order> findOrdersByUser(User user) {
        return orderRepository.findByUserOrderByOrderDateDesc(user);
    }

    public Order findByOrderNumber(String orderNumber) {
        List<Order> orders = orderRepository.findByOrderNumber(orderNumber);
        return orders.isEmpty() ? null : orders.get(0);
    }

    public List<Order> findAll() {
        return orderRepository.findAll();
    }
    
    public void createTestOrders() {
        // Por ahora solo verificamos que el servicio funcione
        System.out.println("Órdenes en base de datos: " + orderRepository.count());
    }
}
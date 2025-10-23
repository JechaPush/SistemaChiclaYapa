package com.example.SistemaChiclayapa.Controller;

import com.example.SistemaChiclayapa.Model.CartItem;
import com.example.SistemaChiclayapa.Model.User;
import com.example.SistemaChiclayapa.Service.CartService;
import com.example.SistemaChiclayapa.Service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import jakarta.servlet.http.HttpSession;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class MenuController {

    @Autowired
    private ProductService productService;
    
    @Autowired
    private CartService cartService;

    @GetMapping("/menu")
    public String menu(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/";
        }
        
        // Verificar si es una nueva sesión y limpiar carrito si es necesario
        Boolean isNewSession = (Boolean) session.getAttribute("isNewSession");
        if (isNewSession == null || isNewSession) {
            // Limpiar carrito para nueva sesión
            cartService.clearCart(session);
            session.setAttribute("isNewSession", false);
            System.out.println("Nueva sesión detectada - Carrito limpiado");
        }
        
        // Pasar el usuario actual
        model.addAttribute("currentUser", currentUser);
        
        // Pasar los productos con descuentos
        model.addAttribute("products", productService.findAll());
        model.addAttribute("categories", productService.getCategories());
        
        // Pasar datos del carrito (ahora debería estar vacío para nuevas sesiones)
        List<CartItem> cartItems = cartService.getCartItems(session);
        BigDecimal cartTotal = cartService.getCartTotal(session);
        int cartItemCount = cartService.getCartItemCount(session);
        
        model.addAttribute("cartItems", cartItems);
        model.addAttribute("cartTotal", cartTotal);
        model.addAttribute("cartItemCount", cartItemCount);
        
        return "menu";
    }
    
    // Endpoint para obtener datos del carrito via AJAX
    @GetMapping("/menu/cart-data")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getCartData(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<CartItem> cartItems = cartService.getCartItems(session);
            BigDecimal cartTotal = cartService.getCartTotal(session);
            int cartCount = cartService.getCartItemCount(session);
            
            response.put("success", true);
            response.put("items", cartItems);
            response.put("total", cartTotal);
            response.put("count", cartCount);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al obtener datos del carrito: " + e.getMessage());
            response.put("items", List.of());
            response.put("total", BigDecimal.ZERO);
            response.put("count", 0);
        }
        
        return ResponseEntity.ok(response);
    }
}
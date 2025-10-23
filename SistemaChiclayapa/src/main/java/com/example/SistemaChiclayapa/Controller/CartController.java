package com.example.SistemaChiclayapa.Controller;

import com.example.SistemaChiclayapa.Model.CartItem;
import com.example.SistemaChiclayapa.Model.User;
import com.example.SistemaChiclayapa.Service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    // Agregar producto al carrito (AJAX)
    @PostMapping("/add/{productId}/ajax")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addToCartAjax(
            @PathVariable Long productId, 
            HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar si el usuario está logueado
            User currentUser = (User) session.getAttribute("currentUser");
            if (currentUser == null) {
                response.put("success", false);
                response.put("message", "Debes iniciar sesión para agregar productos al carrito");
                return ResponseEntity.ok(response);
            }

            // Agregar producto al carrito
            cartService.addToCart(session, productId);
            
            // Obtener datos actualizados del carrito
            List<CartItem> cartItems = cartService.getCartItems(session);
            BigDecimal cartTotal = cartService.getCartTotal(session);
            int cartCount = cartService.getCartItemCount(session);
            
            // Preparar respuesta
            response.put("success", true);
            response.put("message", "Producto agregado al carrito");
            response.put("cartItems", cartItems);
            response.put("cartTotal", cartTotal);
            response.put("cartItemCount", cartCount);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al agregar producto: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    // Agregar producto al carrito
    @PostMapping("/add/{productId}")
    public String addToCart(@PathVariable Long productId, HttpSession session) {
        // Verificar si el usuario está logueado
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null) {
            return "redirect:/";
        }

        cartService.addToCart(session, productId);
        return "redirect:/menu";
    }

    // Eliminar producto del carrito
    @PostMapping("/remove/{productId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> removeFromCart(
            @PathVariable Long productId, 
            HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            cartService.removeFromCart(session, productId);
            
            // Obtener datos actualizados del carrito
            List<CartItem> cartItems = cartService.getCartItems(session);
            BigDecimal cartTotal = cartService.getCartTotal(session);
            int cartCount = cartService.getCartItemCount(session);
            
            response.put("success", true);
            response.put("message", "Producto eliminado del carrito");
            response.put("cartItems", cartItems);
            response.put("cartTotal", cartTotal);
            response.put("cartItemCount", cartCount);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al eliminar producto: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    // Actualizar cantidad de producto
    @PostMapping("/update/{productId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateQuantity(
            @PathVariable Long productId, 
            @RequestParam Integer quantity,
            HttpSession session) {
        
        Map<String, Object> response = new HashMap<>();
        
        try {
            cartService.updateQuantity(session, productId, quantity);
            
            // Obtener datos actualizados del carrito
            List<CartItem> cartItems = cartService.getCartItems(session);
            BigDecimal cartTotal = cartService.getCartTotal(session);
            int cartCount = cartService.getCartItemCount(session);
            
            response.put("success", true);
            response.put("message", "Cantidad actualizada");
            response.put("cartItems", cartItems);
            response.put("cartTotal", cartTotal);
            response.put("cartItemCount", cartCount);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al actualizar cantidad: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    // Obtener datos del carrito
    @GetMapping("/data")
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

    // Limpiar carrito
    @PostMapping("/clear")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> clearCart(HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            cartService.clearCart(session);
            response.put("success", true);
            response.put("message", "Carrito vaciado");
            response.put("cartItems", List.of());
            response.put("cartTotal", BigDecimal.ZERO);
            response.put("cartItemCount", 0);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al vaciar carrito: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }
    
    // Procesar checkout/compra
    @PostMapping("/checkout")
    public String checkout(
            @RequestParam String paymentMethod,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        
        try {
            // Verificar si el usuario está logueado
            User currentUser = (User) session.getAttribute("currentUser");
            if (currentUser == null) {
                redirectAttributes.addFlashAttribute("error", "Debes iniciar sesión para realizar una compra");
                return "redirect:/";
            }
            
            // Verificar si hay productos en el carrito
            List<CartItem> cartItems = cartService.getCartItems(session);
            if (cartItems.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Tu carrito está vacío");
                return "redirect:/menu";
            }
            
            BigDecimal total = cartService.getCartTotal(session);
            
            // Simular procesamiento del pedido
            // Aquí normalmente crearías una orden en la base de datos
            String orderNumber = "ORD-" + System.currentTimeMillis();
            
            // Limpiar el carrito después de la compra exitosa
            cartService.clearCart(session);
            
            // Mensaje de éxito
            redirectAttributes.addFlashAttribute("success", 
                "¡Pedido realizado exitosamente! Número de orden: " + orderNumber + 
                ". Total: S/ " + total.toString() + ". Método de pago: " + paymentMethod);
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", 
                "Error al procesar la compra: " + e.getMessage());
        }
        
        return "redirect:/menu";
    }
    
    // Endpoint para limpiar carrito manualmente (para debugging)
    @PostMapping("/debug/clear")
    public String debugClearCart(HttpSession session, RedirectAttributes redirectAttributes) {
        cartService.clearCart(session);
        session.setAttribute("isNewSession", true);
        redirectAttributes.addFlashAttribute("success", "Carrito limpiado manualmente");
        return "redirect:/menu";
    }
}
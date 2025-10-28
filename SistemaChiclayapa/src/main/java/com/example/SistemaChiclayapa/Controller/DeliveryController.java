package com.example.SistemaChiclayapa.Controller;

import com.example.SistemaChiclayapa.Model.Delivery;
import com.example.SistemaChiclayapa.Model.User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.Map;

@Controller
public class DeliveryController {
    
    // Endpoint para User con rol DELIVERY
    @GetMapping("/menuDelivery")
    public String menuDelivery(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null || currentUser.getRole() != User.UserRole.DELIVERY) {
            return "redirect:/";
        }
        model.addAttribute("currentUser", currentUser);
        return "menuDelivery";
    }

    // Endpoint original para entidad Delivery
    @GetMapping("/delivery")
    public String deliveryDashboard(Model model, HttpSession session) {
        Delivery currentDelivery = (Delivery) session.getAttribute("currentDelivery");
        if (currentDelivery == null) {
            return "redirect:/";
        }
        model.addAttribute("currentDelivery", currentDelivery);
        return "menuDelivery";
    }

    @PostMapping("/accept-order")
    @ResponseBody
    public Map<String, Object> acceptOrder(@RequestParam String orderId, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            Delivery currentDelivery = (Delivery) session.getAttribute("currentDelivery");
            if (currentDelivery == null) {
                response.put("success", false);
                response.put("message", "Sesion expirada");
                return response;
            }
            response.put("success", true);
            response.put("message", "Pedido " + orderId + " aceptado correctamente");
            response.put("orderId", orderId);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al aceptar el pedido: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/reject-order")
    @ResponseBody
    public Map<String, Object> rejectOrder(@RequestParam String orderId, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            Delivery currentDelivery = (Delivery) session.getAttribute("currentDelivery");
            if (currentDelivery == null) {
                response.put("success", false);
                response.put("message", "Sesion expirada");
                return response;
            }
            response.put("success", true);
            response.put("message", "Pedido " + orderId + " rechazado");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al rechazar el pedido: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/mark-picked-up")
    @ResponseBody
    public Map<String, Object> markPickedUp(@RequestParam String orderId, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            Delivery currentDelivery = (Delivery) session.getAttribute("currentDelivery");
            if (currentDelivery == null) {
                response.put("success", false);
                response.put("message", "Sesion expirada");
                return response;
            }
            response.put("success", true);
            response.put("message", "Pedido " + orderId + " marcado como recogido");
            response.put("newStatus", "EN_CAMINO");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al marcar como recogido: " + e.getMessage());
        }
        return response;
    }

    @PostMapping("/mark-delivered")
    @ResponseBody
    public Map<String, Object> markDelivered(@RequestParam String orderId, HttpSession session) {
        Map<String, Object> response = new HashMap<>();
        try {
            Delivery currentDelivery = (Delivery) session.getAttribute("currentDelivery");
            if (currentDelivery == null) {
                response.put("success", false);
                response.put("message", "Sesion expirada");
                return response;
            }
            response.put("success", true);
            response.put("message", "Pedido " + orderId + " marcado como entregado");
            response.put("newStatus", "ENTREGADO");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error al marcar como entregado: " + e.getMessage());
        }
        return response;
    }
}
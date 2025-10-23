package com.example.SistemaChiclayapa.Controller;

import com.example.SistemaChiclayapa.Model.Delivery;
import com.example.SistemaChiclayapa.Model.User;
import com.example.SistemaChiclayapa.Service.DeliveryService;
import com.example.SistemaChiclayapa.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private DeliveryService deliveryService;

    @Autowired
    private com.example.SistemaChiclayapa.Service.RestaurantService restaurantService;

    @PostMapping("/login")
    public String login(@RequestParam String email, 
                       @RequestParam String password,
                       HttpSession session,
                       RedirectAttributes redirectAttributes) {
        try {
            System.out.println("=== LOGIN ATTEMPT ===");
            System.out.println("Email: " + email);
            System.out.println("Password: " + password);
            

            // Intentar autenticación como usuario normal
            User user = userService.authenticate(email, password);
            if (user != null) {
                System.out.println("Usuario autenticado: " + user.getEmail());
                session.setAttribute("currentUser", user);
                session.setAttribute("isNewSession", true); // Marcar como nueva sesión
                return "redirect:/menu";
            }

            // Intentar autenticación como delivery
            Delivery delivery = deliveryService.authenticate(email, password);
            if (delivery != null) {
                System.out.println("Delivery autenticado: " + delivery.getEmail());
                session.setAttribute("currentDelivery", delivery);
                session.setAttribute("isNewSession", true); // Marcar como nueva sesión
                return "redirect:/delivery";
            }

            // Intentar autenticación como restaurante
            com.example.SistemaChiclayapa.Model.Restaurant restaurant = restaurantService.authenticate(email, password);
            if (restaurant != null) {
                System.out.println("Restaurante autenticado: " + restaurant.getEmail());
                session.setAttribute("currentRestaurant", restaurant);
                session.setAttribute("isNewSession", true); // Marcar como nueva sesión
                return "redirect:/menuRestaurante";
            }

            System.out.println("Credenciales inválidas para: " + email);
            redirectAttributes.addFlashAttribute("error", "Credenciales invalidas");
            return "redirect:/";
            
        } catch (Exception e) {
            System.out.println("Error durante login: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error: " + e.getMessage());
            return "redirect:/";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
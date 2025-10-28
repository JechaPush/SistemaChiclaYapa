package com.example.SistemaChiclayapa.Controller;

import com.example.SistemaChiclayapa.Model.User;
import com.example.SistemaChiclayapa.Service.DeliveryService;
import com.example.SistemaChiclayapa.Service.RestaurantService;
import com.example.SistemaChiclayapa.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class MenuAdministradorController {

    @Autowired
    private UserService userService;

    @Autowired
    private RestaurantService restaurantService;

    @Autowired
    private DeliveryService deliveryService;

    @GetMapping("/menuAdministrador")
    public String adminMenu(Model model, HttpSession session) {
        User currentUser = (User) session.getAttribute("currentUser");
        if (currentUser == null || !currentUser.isAdmin()) {
            // Si no está autenticado o no es ADMIN, redirigimos al inicio
            return "redirect:/";
        }

        // Pasar datos básicos al template
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("users", userService.findAll());
        model.addAttribute("restaurants", restaurantService.findAll());
        model.addAttribute("deliveries", deliveryService.findAll());

        // Estadísticas simples (puede ampliarse)
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userService.findAll().size());
        stats.put("totalRestaurants", restaurantService.findAll().size());
        stats.put("activeOrders", 0);
        stats.put("monthSales", 0);
        model.addAttribute("stats", stats);

        return "menuAdministrador";
    }

    // Endpoint de desarrollo: busca un usuario ADMIN en la BD y lo pone en sesión
    // Esto facilita reproducir el acceso al panel admin sin conocer la contraseña.
    @GetMapping("/dev/login-admin")
    public String devLoginAsAdmin(HttpSession session) {
        List<User> all = userService.findAll();
        for (User u : all) {
            if (u != null && u.isAdmin()) {
                session.setAttribute("currentUser", u);
                session.setAttribute("isNewSession", true);
                return "redirect:/menuAdministrador";
            }
        }
        // Si no se encontró admin, volver al inicio
        return "redirect:/";
    }
}

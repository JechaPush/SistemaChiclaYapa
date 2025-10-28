package com.example.SistemaChiclayapa.Controller;

import com.example.SistemaChiclayapa.Model.User;
import com.example.SistemaChiclayapa.Service.DeliveryService;
import com.example.SistemaChiclayapa.Service.RestaurantService;
import com.example.SistemaChiclayapa.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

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
        
        // Filtrar usuarios por rol: solo CUSTOMER en la sección de usuarios
        model.addAttribute("users", userService.findByRole(User.UserRole.CUSTOMER));
        
        // Filtrar usuarios con rol RESTAURANT para la sección de restaurantes
        model.addAttribute("restaurantUsers", userService.findByRole(User.UserRole.RESTAURANT));
        
        // Lista de restaurantes (entidades Restaurant)
        model.addAttribute("restaurants", restaurantService.findAll());
        
        // Filtrar usuarios con rol DELIVERY para la sección de repartidores
        model.addAttribute("deliveryUsers", userService.findByRole(User.UserRole.DELIVERY));
        
        // Lista de deliveries (entidades Delivery)
        model.addAttribute("deliveries", deliveryService.findAll());
        
        // Lista de usuarios con rol ADMIN para el modal
        model.addAttribute("adminUsers", userService.findByRole(User.UserRole.ADMIN));

        // Estadísticas simples (puede ampliarse)
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userService.findByRole(User.UserRole.CUSTOMER).size());
        stats.put("totalRestaurants", restaurantService.findAll().size());
        stats.put("activeOrders", 0);
        stats.put("monthSales", 0);
        model.addAttribute("stats", stats);

        return "menuAdministrador";
    }
    
    // Endpoint para crear un nuevo administrador
    @PostMapping("/menuAdministrador/create-admin")
    public String createAdmin(@RequestParam String name,
                             @RequestParam String lastName,
                             @RequestParam String email,
                             @RequestParam String password,
                             @RequestParam(required = false) String phone,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        try {
            User admin = new User();
            admin.setName(name);
            admin.setLastName(lastName);
            admin.setEmail(email);
            admin.setPassword(password);
            admin.setPhone(phone);
            admin.setRole(User.UserRole.ADMIN);
            admin.setEnabled(true);
            
            userService.register(admin);
            redirectAttributes.addFlashAttribute("message", "Administrador creado exitosamente");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al crear administrador: " + e.getMessage());
        }
        
        return "redirect:/menuAdministrador";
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

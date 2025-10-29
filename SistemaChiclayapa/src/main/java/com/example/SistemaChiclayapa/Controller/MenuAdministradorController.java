package com.example.SistemaChiclayapa.Controller;

import com.example.SistemaChiclayapa.Model.User;
import com.example.SistemaChiclayapa.Service.DeliveryService;
import com.example.SistemaChiclayapa.Service.RestaurantService;
import com.example.SistemaChiclayapa.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
    
    // Endpoint para modificar un restaurante (usuario con rol RESTAURANT)
    @PostMapping("/menuAdministrador/restaurant/{id}/update")
    public String updateRestaurant(@PathVariable Long id,
                                  @RequestParam String name,
                                  @RequestParam String lastName,
                                  @RequestParam String email,
                                  @RequestParam(required = false) String phone,
                                  RedirectAttributes redirectAttributes) {
        try {
            User restaurant = userService.findById(id);
            if (restaurant != null && restaurant.getRole() == User.UserRole.RESTAURANT) {
                restaurant.setName(name);
                restaurant.setLastName(lastName);
                restaurant.setEmail(email);
                restaurant.setPhone(phone);
                userService.updateUser(restaurant);
                redirectAttributes.addFlashAttribute("message", "Restaurante actualizado exitosamente");
            } else {
                redirectAttributes.addFlashAttribute("error", "Restaurante no encontrado");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar restaurante: " + e.getMessage());
        }
        return "redirect:/menuAdministrador";
    }
    
    // Endpoint para cambiar el estado de un restaurante
    @PostMapping("/menuAdministrador/restaurant/{id}/toggle-status")
    public String toggleRestaurantStatus(@PathVariable Long id,
                                        RedirectAttributes redirectAttributes) {
        try {
            User restaurant = userService.findById(id);
            if (restaurant != null && restaurant.getRole() == User.UserRole.RESTAURANT) {
                restaurant.setEnabled(restaurant.getEnabled() != null ? !restaurant.getEnabled() : true);
                userService.updateUser(restaurant);
                redirectAttributes.addFlashAttribute("message", "Estado del restaurante actualizado");
            } else {
                redirectAttributes.addFlashAttribute("error", "Restaurante no encontrado");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al cambiar estado: " + e.getMessage());
        }
        return "redirect:/menuAdministrador";
    }
    
    // Endpoint para eliminar un restaurante
    @PostMapping("/menuAdministrador/restaurant/{id}/delete")
    public String deleteRestaurant(@PathVariable Long id,
                                  RedirectAttributes redirectAttributes) {
        try {
            User restaurant = userService.findById(id);
            if (restaurant != null && restaurant.getRole() == User.UserRole.RESTAURANT) {
                userService.deleteById(id);
                redirectAttributes.addFlashAttribute("message", "Restaurante eliminado exitosamente");
            } else {
                redirectAttributes.addFlashAttribute("error", "Restaurante no encontrado");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar restaurante: " + e.getMessage());
        }
        return "redirect:/menuAdministrador";
    }
    
    // ========== GESTIÓN DE USUARIOS (CUSTOMER) ==========
    
    // Endpoint para actualizar un usuario
    @PostMapping("/menuAdministrador/user/{id}/update")
    public String updateUser(@PathVariable Long id,
                            @RequestParam String name,
                            @RequestParam String lastName,
                            @RequestParam String email,
                            @RequestParam(required = false) String phone,
                            @RequestParam(required = false) String address,
                            RedirectAttributes redirectAttributes) {
        try {
            System.out.println("=== ACTUALIZAR USUARIO ===");
            System.out.println("ID: " + id);
            System.out.println("Name: " + name);
            System.out.println("LastName: " + lastName);
            System.out.println("Email: " + email);
            System.out.println("Phone: " + phone);
            System.out.println("Address: " + address);
            
            User user = userService.findById(id);
            if (user != null && user.getRole() == User.UserRole.CUSTOMER) {
                System.out.println("Usuario encontrado: " + user.getEmail());
                System.out.println("Password antes: " + user.getPassword());
                
                user.setName(name);
                user.setLastName(lastName);
                user.setEmail(email);
                user.setPhone(phone);
                user.setAddress(address);
                
                User updated = userService.updateUserWithoutPassword(user);
                System.out.println("Usuario actualizado");
                System.out.println("Password después: " + updated.getPassword());
                
                redirectAttributes.addFlashAttribute("message", "Usuario actualizado exitosamente");
            } else {
                redirectAttributes.addFlashAttribute("error", "Usuario no encontrado");
            }
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error al actualizar usuario: " + e.getMessage());
        }
        return "redirect:/menuAdministrador";
    }
    
    // Endpoint para cambiar el estado de un usuario
    @PostMapping("/menuAdministrador/user/{id}/toggle-status")
    public String toggleUserStatus(@PathVariable Long id,
                                   RedirectAttributes redirectAttributes) {
        try {
            System.out.println("=== CAMBIAR ESTADO USUARIO ===");
            System.out.println("ID: " + id);
            
            User user = userService.findById(id);
            if (user != null && user.getRole() == User.UserRole.CUSTOMER) {
                System.out.println("Usuario encontrado: " + user.getEmail());
                System.out.println("Enabled antes: " + user.getEnabled());
                System.out.println("Password antes: " + user.getPassword());
                
                user.setEnabled(user.getEnabled() != null ? !user.getEnabled() : true);
                
                System.out.println("Enabled después: " + user.getEnabled());
                
                User updated = userService.updateUserWithoutPassword(user);
                
                System.out.println("Password después: " + updated.getPassword());
                
                String status = user.getEnabled() ? "activado" : "desactivado";
                redirectAttributes.addFlashAttribute("message", "Usuario " + status + " exitosamente");
            } else {
                redirectAttributes.addFlashAttribute("error", "Usuario no encontrado");
            }
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error al cambiar estado: " + e.getMessage());
        }
        return "redirect:/menuAdministrador";
    }
    
    // Endpoint para eliminar un usuario
    @PostMapping("/menuAdministrador/user/{id}/delete")
    public String deleteUser(@PathVariable Long id,
                           RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findById(id);
            if (user != null && user.getRole() == User.UserRole.CUSTOMER) {
                userService.deleteById(id);
                redirectAttributes.addFlashAttribute("message", "Usuario eliminado exitosamente");
            } else {
                redirectAttributes.addFlashAttribute("error", "Usuario no encontrado");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar usuario: " + e.getMessage());
        }
        return "redirect:/menuAdministrador";
    }
    
    // ========== GESTIÓN DE REPARTIDORES (DELIVERY) ==========
    
    // Endpoint para actualizar un repartidor
    @PostMapping("/menuAdministrador/delivery/{id}/update")
    public String updateDelivery(@PathVariable Long id,
                                 @RequestParam String name,
                                 @RequestParam String lastName,
                                 @RequestParam String email,
                                 @RequestParam(required = false) String phone,
                                 @RequestParam(required = false) String address,
                                 RedirectAttributes redirectAttributes) {
        try {
            User delivery = userService.findById(id);
            if (delivery != null && delivery.getRole() == User.UserRole.DELIVERY) {
                delivery.setName(name);
                delivery.setLastName(lastName);
                delivery.setEmail(email);
                delivery.setPhone(phone);
                delivery.setAddress(address);
                userService.updateUser(delivery);
                redirectAttributes.addFlashAttribute("message", "Repartidor actualizado exitosamente");
            } else {
                redirectAttributes.addFlashAttribute("error", "Repartidor no encontrado");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al actualizar repartidor: " + e.getMessage());
        }
        return "redirect:/menuAdministrador";
    }
    
    // Endpoint para cambiar el estado de un repartidor
    @PostMapping("/menuAdministrador/delivery/{id}/toggle-status")
    public String toggleDeliveryStatus(@PathVariable Long id,
                                      RedirectAttributes redirectAttributes) {
        try {
            User delivery = userService.findById(id);
            if (delivery != null && delivery.getRole() == User.UserRole.DELIVERY) {
                delivery.setEnabled(delivery.getEnabled() != null ? !delivery.getEnabled() : true);
                userService.updateUser(delivery);
                redirectAttributes.addFlashAttribute("message", "Estado del repartidor actualizado");
            } else {
                redirectAttributes.addFlashAttribute("error", "Repartidor no encontrado");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al cambiar estado: " + e.getMessage());
        }
        return "redirect:/menuAdministrador";
    }
    
    // Endpoint para eliminar un repartidor
    @PostMapping("/menuAdministrador/delivery/{id}/delete")
    public String deleteDelivery(@PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        try {
            User delivery = userService.findById(id);
            if (delivery != null && delivery.getRole() == User.UserRole.DELIVERY) {
                userService.deleteById(id);
                redirectAttributes.addFlashAttribute("message", "Repartidor eliminado exitosamente");
            } else {
                redirectAttributes.addFlashAttribute("error", "Repartidor no encontrado");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al eliminar repartidor: " + e.getMessage());
        }
        return "redirect:/menuAdministrador";
    }
    
    // Endpoint para aprobar un repartidor
    @PostMapping("/menuAdministrador/delivery/{id}/approve")
    public String approveDelivery(@PathVariable Long id,
                                  RedirectAttributes redirectAttributes) {
        try {
            User delivery = userService.findById(id);
            if (delivery != null && delivery.getRole() == User.UserRole.DELIVERY) {
                delivery.setApprovalStatus(User.ApprovalStatus.APPROVED);
                delivery.setEnabled(true);
                // ⚠️ IMPORTANTE: Usar updateUserWithoutPassword para evitar doble hasheo
                userService.updateUserWithoutPassword(delivery);
                redirectAttributes.addFlashAttribute("message", "Repartidor aprobado exitosamente");
            } else {
                redirectAttributes.addFlashAttribute("error", "Repartidor no encontrado");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al aprobar repartidor: " + e.getMessage());
        }
        return "redirect:/menuAdministrador";
    }
    
    // Endpoint para rechazar un repartidor
    @PostMapping("/menuAdministrador/delivery/{id}/reject")
    public String rejectDelivery(@PathVariable Long id,
                                RedirectAttributes redirectAttributes) {
        try {
            User delivery = userService.findById(id);
            if (delivery != null && delivery.getRole() == User.UserRole.DELIVERY) {
                delivery.setApprovalStatus(User.ApprovalStatus.REJECTED);
                delivery.setEnabled(false);
                // ⚠️ IMPORTANTE: Usar updateUserWithoutPassword para evitar doble hasheo
                userService.updateUserWithoutPassword(delivery);
                redirectAttributes.addFlashAttribute("message", "Repartidor rechazado");
            } else {
                redirectAttributes.addFlashAttribute("error", "Repartidor no encontrado");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al rechazar repartidor: " + e.getMessage());
        }
        return "redirect:/menuAdministrador";
    }
}



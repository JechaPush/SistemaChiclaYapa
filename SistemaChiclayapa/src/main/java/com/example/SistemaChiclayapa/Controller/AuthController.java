package com.example.SistemaChiclayapa.Controller;

import com.example.SistemaChiclayapa.Model.Delivery;
import com.example.SistemaChiclayapa.Model.User;
import com.example.SistemaChiclayapa.Service.DeliveryService;
import com.example.SistemaChiclayapa.Service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

@Controller
@RequestMapping("/auth")
public class AuthController {

    // Controlador de autenticación y registro.
    // Contiene endpoints para:
    // - Mostrar/activar el modal de registro en la página principal (/auth/register)
    // - Registrar usuarios y restaurantes
    // - Login y logout
    // Comentarios en español añadidos para facilitar mantenimiento y revisión.
    @Autowired
    private UserService userService;

    @Autowired
    private DeliveryService deliveryService;

    @Autowired
    private com.example.SistemaChiclayapa.Service.RestaurantService restaurantService;

    // Mostrar formulario de registro de restaurante
    @GetMapping("/register/restaurant")
    public String showRestaurantRegisterForm() {
        return "auth/register-restaurant";
    }

    // Procesar registro de restaurante
    @PostMapping("/register/restaurant")
    public String registerRestaurant(@RequestParam String businessName,
                                     @RequestParam String ruc,
                                     @RequestParam String email,
                                     @RequestParam String password,
                                     @RequestParam String ownerName,
                                     @RequestParam String ownerLastName,
                                     @RequestParam(required = false) String phone,
                                     @RequestParam(required = false) String address,
                                     @RequestParam(required = false) String category,
                                     @RequestParam(required = false) String description,
                                     @RequestParam(required = false) String businessHours,
                                     RedirectAttributes redirectAttributes) {
        try {
            com.example.SistemaChiclayapa.Model.Restaurant r = new com.example.SistemaChiclayapa.Model.Restaurant();
            r.setBusinessName(businessName);
            r.setRuc(ruc);
            r.setEmail(email);
            r.setPassword(password);
            r.setOwnerName(ownerName);
            r.setOwnerLastName(ownerLastName);
            r.setPhone(phone);
            r.setAddress(address);
            r.setCategory(category);
            r.setDescription(description);
            r.setBusinessHours(businessHours);

            restaurantService.register(r);
            redirectAttributes.addFlashAttribute("message", "Registro de restaurante enviado. Espera aprobación.");
            return "redirect:/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al registrar restaurante: " + e.getMessage());
            return "redirect:/auth/register/restaurant";
        }
    }
    
    // Procesar registro de delivery
    @PostMapping("/register/delivery")
    public String registerDelivery(@RequestParam String name,
                                   @RequestParam String lastName,
                                   @RequestParam String email,
                                   @RequestParam String phone,
                                   @RequestParam String address,
                                   @RequestParam String documentType,
                                   @RequestParam String documentNumber,
                                   @RequestParam String vehicleType,
                                   @RequestParam(required = false) String vehiclePlate,
                                   @RequestParam(required = false) String licenseNumber,
                                   @RequestParam String password,
                                   RedirectAttributes redirectAttributes) {
        try {
            // 🔍 DEBUG: Log de contraseña recibida en registro
            System.out.println("========================================");
            System.out.println("📝 REGISTRO DE DELIVERY");
            System.out.println("Email: " + email);
            System.out.println("Password RECIBIDA (texto plano): " + password);
            System.out.println("========================================");
            
            // Crear usuario con rol DELIVERY y estado PENDING
            User deliveryUser = new User();
            deliveryUser.setName(name);
            deliveryUser.setLastName(lastName);
            deliveryUser.setEmail(email);
            deliveryUser.setPassword(password);
            deliveryUser.setPhone(phone);
            deliveryUser.setAddress(address);
            deliveryUser.setRole(User.UserRole.DELIVERY);
            deliveryUser.setApprovalStatus(User.ApprovalStatus.PENDING); // Estado pendiente
            deliveryUser.setEnabled(false); // Deshabilitado hasta aprobar
            
            // Guardar información adicional en campos disponibles
            // Puedes crear campos adicionales si es necesario
            
            userService.register(deliveryUser);
            redirectAttributes.addFlashAttribute("message", "Solicitud de delivery enviada. Espera la aprobación del administrador.");
            return "redirect:/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al registrar delivery: " + e.getMessage());
            return "redirect:/";
        }
    }

    // Mostrar modal de registro (abrir home y activar modal)
    @GetMapping("/register")
    public String showRegister(Model model) {
        model.addAttribute("openRegister", true);
        return "index";
    }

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
                
                // Si el usuario es ADMIN, redirigir al panel de administrador
                if (user.isAdmin()) {
                    return "redirect:/menuAdministrador";
                }
                
                // Si el usuario es DELIVERY, redirigir al panel de delivery
                if (user.getRole() == User.UserRole.DELIVERY) {
                    return "redirect:/menuDelivery";
                }
                
                // Si el usuario es RESTAURANT, redirigir al panel de restaurante
                if (user.getRole() == User.UserRole.RESTAURANT) {
                    return "redirect:/menuRestaurante";
                }
                
                // Si es CUSTOMER, redirigir al menú normal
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

    @PostMapping("/register")
    public String registerUser(HttpSession session,
                               @RequestParam String name,
                               @RequestParam String lastName,
                               @RequestParam String email,
                               @RequestParam String password,
                               @RequestParam(required = false) String phone,
                               @RequestParam(required = false) String gender,
                               @RequestParam(required = false) String address,
                               @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate birthdate,
                               @RequestParam(required = false) String avatar,
                               RedirectAttributes redirectAttributes) {
        try {
            User u = new User();
            u.setName(name);
            u.setLastName(lastName);
            u.setEmail(email);
            u.setPassword(password);
            u.setPhone(phone);
            u.setGender(gender);
            u.setAddress(address);
            // set optional fields from the registration form
            u.setBirthdate(birthdate);
            u.setAvatar(avatar);
            // Debug: print received registration fields to console
            System.out.println("=== REGISTER RECEIVED ===");
            System.out.println("name=" + name + ", lastName=" + lastName + ", email=" + email + ", password=" + password);
            System.out.println("phone=" + phone + ", gender=" + gender + ", address=" + address + ", birthdate=" + birthdate + ", avatar=" + avatar);
            userService.register(u);
            redirectAttributes.addFlashAttribute("message", "Registro exitoso. Por favor inicia sesión.");
            return "redirect:/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error al registrar: " + e.getMessage());
            return "redirect:/";
        }
    }
}
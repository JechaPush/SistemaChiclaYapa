package com.example.SistemaChiclayapa.Service;

import com.example.SistemaChiclayapa.Model.User;
import com.example.SistemaChiclayapa.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.time.LocalDate;
import java.util.List;

@Service
public class UserService {
    // Servicio para usuarios finales (clientes).
    // Responsabilidades principales:
    // - Inicializar datos de prueba si la BD está vacía (@PostConstruct)
    // - Registrar usuarios codificando la contraseña con BCrypt
    // - Autenticar usuarios usando PasswordEncoder.matches
    // - Operaciones CRUD básicas sobre usuarios
    
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostConstruct
    public void initSampleData() {
        if (userRepository.count() == 0) {
            User sampleUser = new User("Daniela", "Díaz", "daniela@test.com", "123456");
            sampleUser.setPhone("+51 987654321");
            sampleUser.setAddress("Av. Balta 123, Chiclayo");
            sampleUser.setGender("femenino");
            sampleUser.setAvatar("Imagen");
            sampleUser.setBirthdate(LocalDate.of(1995, 5, 15));
            // encode sample password before saving
            if (sampleUser.getPassword() != null) {
                sampleUser.setPassword(passwordEncoder.encode(sampleUser.getPassword()));
            }
            userRepository.save(sampleUser);
        }
    }

    public User authenticate(String email, String password) {
        // Authenticate against stored users
        System.out.println("=== AUTHENTICATE USER ===");
        System.out.println("Email: " + email);
        System.out.println("Password recibida: " + password);
        
        User user = userRepository.findByEmail(email).orElse(null);
        if (user != null) {
            System.out.println("Usuario encontrado: " + user.getEmail());
            System.out.println("Rol: " + user.getRole());
            System.out.println("Enabled: " + user.getEnabled());
            System.out.println("ApprovalStatus: " + user.getApprovalStatus());
            System.out.println("Password hash en DB: " + user.getPassword());
            
            // Verificar que la contraseña sea correcta
            boolean passwordMatches = password != null && passwordEncoder.matches(password, user.getPassword());
            System.out.println("¿Contraseña coincide? " + passwordMatches);
            System.out.println("PasswordEncoder tipo: " + passwordEncoder.getClass().getName());
            
            if (passwordMatches) {
                // Verificar que el usuario esté habilitado
                if (user.getEnabled() == null || !user.getEnabled()) {
                    System.out.println("❌ Usuario deshabilitado: " + email);
                    return null; // Usuario deshabilitado
                }
                
                // Verificar que el usuario esté aprobado (solo para DELIVERY y RESTAURANT)
                if (user.getRole() == User.UserRole.DELIVERY || user.getRole() == User.UserRole.RESTAURANT) {
                    if (user.getApprovalStatus() != User.ApprovalStatus.APPROVED) {
                        System.out.println("❌ Usuario no aprobado: " + email + " - Estado: " + user.getApprovalStatus());
                        return null; // Usuario no aprobado
                    }
                }
                
                System.out.println("✅ Autenticación exitosa para: " + email);
                return user; // Todo OK
            } else {
                System.out.println("❌ Contraseña incorrecta para: " + email);
            }
            return null;
        }
        System.out.println("❌ Usuario no encontrado: " + email);
        // fallback: no user found
        return null;
    }

    public User register(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email ya está registrado");
        }
        // encode password before saving
        if (user.getPassword() != null) {
            String plainPassword = user.getPassword();
            String hashedPassword = passwordEncoder.encode(user.getPassword());
            user.setPassword(hashedPassword);
            
            // 🔍 DEBUG: Log del hasheo
            System.out.println("🔐 PASSWORD HASHEADA:");
            System.out.println("   Texto plano: " + plainPassword);
            System.out.println("   Hash generado: " + hashedPassword);
            System.out.println("========================================");
        }
        User saved = userRepository.save(user);
        // Debug: log saved user info
        System.out.println("=== USER SAVED === id=" + saved.getId() + ", email=" + saved.getEmail());
        return saved;
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public User updateUser(User user) {
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            // preserve existing password
            User existing = userRepository.findById(user.getId()).orElse(null);
            if (existing != null) {
                user.setPassword(existing.getPassword());
            }
        }
        return userRepository.save(user);
    }

    // Método para actualizar usuario SIN modificar la contraseña (evita doble hasheo)
    public User updateUserWithoutPassword(User user) {
        User existing = userRepository.findById(user.getId()).orElse(null);
        if (existing != null) {
            // Preservar la contraseña existente
            user.setPassword(existing.getPassword());
        }
        return userRepository.save(user);
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }
    
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }
    
    public void createTestUser() {
        // El método @PostConstruct ya inicializa el usuario
        if (userRepository.count() == 0) {
            initSampleData();
        }
        System.out.println("Usuarios en base de datos: " + userRepository.count());
    }
    
    // Filtrar usuarios por rol
    public List<User> findByRole(User.UserRole role) {
        return userRepository.findAll().stream()
                .filter(user -> user.getRole() == role)
                .toList();
    }
}
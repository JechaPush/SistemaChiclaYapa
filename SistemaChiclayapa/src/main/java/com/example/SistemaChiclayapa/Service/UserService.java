package com.example.SistemaChiclayapa.Service;

import com.example.SistemaChiclayapa.Model.User;
import com.example.SistemaChiclayapa.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.annotation.PostConstruct;
import java.time.LocalDate;
import java.util.List;

@Service
public class UserService {
    
    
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
           
            if (sampleUser.getPassword() != null) {
                sampleUser.setPassword(passwordEncoder.encode(sampleUser.getPassword()));
            }
            userRepository.save(sampleUser);
        }
    }

    public User authenticate(String email, String password) {
        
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
            
           
            boolean passwordMatches = password != null && passwordEncoder.matches(password, user.getPassword());
            System.out.println("¿Contraseña coincide? " + passwordMatches);
            System.out.println("PasswordEncoder tipo: " + passwordEncoder.getClass().getName());
            
            if (passwordMatches) {
                
                if (user.getEnabled() == null || !user.getEnabled()) {
                    System.out.println("❌ Usuario deshabilitado: " + email);
                    return null; 
                }
                
                
                if (user.getRole() == User.UserRole.DELIVERY || user.getRole() == User.UserRole.RESTAURANT) {
                    if (user.getApprovalStatus() != User.ApprovalStatus.APPROVED) {
                        System.out.println("❌ Usuario no aprobado: " + email + " - Estado: " + user.getApprovalStatus());
                        return null; 
                    }
                }
                
                System.out.println("✅ Autenticación exitosa para: " + email);
                return user; 
            } else {
                System.out.println("❌ Contraseña incorrecta para: " + email);
            }
            return null;
        }
        System.out.println("❌ Usuario no encontrado: " + email);
       
        return null;
    }

    public User register(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email ya está registrado");
        }
        
        if (user.getPassword() != null) {
            String plainPassword = user.getPassword();
            String hashedPassword = passwordEncoder.encode(user.getPassword());
            user.setPassword(hashedPassword);
            
            
            System.out.println("🔐 PASSWORD HASHEADA:");
            System.out.println("   Texto plano: " + plainPassword);
            System.out.println("   Hash generado: " + hashedPassword);
            System.out.println("========================================");
        }
        User saved = userRepository.save(user);
       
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
            
            User existing = userRepository.findById(user.getId()).orElse(null);
            if (existing != null) {
                user.setPassword(existing.getPassword());
            }
        }
        return userRepository.save(user);
    }

    
    @Transactional
    public User updateUserWithoutPassword(User user) {
        System.out.println("=== UPDATE USER WITHOUT PASSWORD ===");
        System.out.println("User ID: " + user.getId());
        System.out.println("User Email: " + user.getEmail());
        System.out.println("Password recibida: " + user.getPassword());
        
        User existing = userRepository.findById(user.getId()).orElse(null);
        if (existing != null) {
            System.out.println("Usuario existente encontrado");
            System.out.println("Password existente: " + existing.getPassword());
            
            user.setPassword(existing.getPassword());
            System.out.println("Password preservada: " + user.getPassword());
        }
        
        User saved = userRepository.save(user);
        System.out.println("Usuario guardado con password: " + saved.getPassword());
        System.out.println("========================================");
        return saved;
    }
    /*listar todos los usuarios*/
    public List<User> findAll() {
        return userRepository.findAll();
    }
    /*Lee un usuario por su ID*/
    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }
    /*eliminar un usuario por su ID*/
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }
    /*verificar si un usuario existe por su email*/
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
    
    public void createTestUser() {
        
        if (userRepository.count() == 0) {
            initSampleData();
        }
        System.out.println("Usuarios en base de datos: " + userRepository.count());
    }
    
    
    public List<User> findByRole(User.UserRole role) {
        return userRepository.findAll().stream()
                .filter(user -> user.getRole() == role)
                .toList();
    }
}
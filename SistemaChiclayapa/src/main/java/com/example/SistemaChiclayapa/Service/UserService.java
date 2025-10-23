package com.example.SistemaChiclayapa.Service;

import com.example.SistemaChiclayapa.Model.User;
import com.example.SistemaChiclayapa.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.time.LocalDate;
import java.util.List;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;

    @PostConstruct
    public void initSampleData() {
        if (userRepository.count() == 0) {
            User sampleUser = new User("Daniela", "Díaz", "daniela@test.com", "123456");
            sampleUser.setPhone("+51 987654321");
            sampleUser.setAddress("Av. Balta 123, Chiclayo");
            sampleUser.setGender("femenino");
            sampleUser.setAvatar("Imagen");
            sampleUser.setBirthdate(LocalDate.of(1995, 5, 15));
            userRepository.save(sampleUser);
        }
    }

    public User authenticate(String email, String password) {
        // Hardcodear usuario de prueba
        if (email.equals("daniela@test.com") && password.equals("123456")) {
            User user = new User("Daniela", "Díaz", email, password);
            user.setPhone("+51 987654321");
            user.setAddress("Av. Balta 123, Chiclayo");
            user.setGender("femenino");
            user.setAvatar("Imagen");
            user.setBirthdate(LocalDate.of(1995, 5, 15));
            return user;
        }
        // Puedes agregar más usuarios de prueba aquí
        return null;
    }

    public User register(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email ya está registrado");
        }
        return userRepository.save(user);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    public User updateUser(User user) {
        return userRepository.save(user);
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }
    
    public void createTestUser() {
        // El método @PostConstruct ya inicializa el usuario
        if (userRepository.count() == 0) {
            initSampleData();
        }
        System.out.println("Usuarios en base de datos: " + userRepository.count());
    }
}
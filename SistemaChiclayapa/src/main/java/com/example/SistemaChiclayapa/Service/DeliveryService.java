package com.example.SistemaChiclayapa.Service;

import com.example.SistemaChiclayapa.Model.Delivery;
import com.example.SistemaChiclayapa.Repository.DeliveryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class DeliveryService {
    
    @Autowired
    private DeliveryRepository deliveryRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Servicio de deliveries.
    // - Al guardar/registrar, se codifica la contraseña con BCrypt.
    // - Para autenticar se usa passwordEncoder.matches en lugar de comparar texto plano.
    
    // Crear nuevo delivery
    public Delivery save(Delivery delivery) {
        delivery.setCreatedAt(LocalDateTime.now());
        delivery.setUpdatedAt(LocalDateTime.now());
        // Codificar contraseña antes de persistir si existe
        if (delivery.getPassword() != null) {
            delivery.setPassword(passwordEncoder.encode(delivery.getPassword()));
        }
        return deliveryRepository.save(delivery);
    }
    
    // Buscar por email
    public Optional<Delivery> findByEmail(String email) {
        return deliveryRepository.findByEmail(email);
    }
    
    // Autenticar delivery
    public Delivery authenticate(String email, String password) {
        Optional<Delivery> deliveryOpt = deliveryRepository.findByEmail(email);
        if (deliveryOpt.isPresent()) {
            Delivery delivery = deliveryOpt.get();
            if (password != null && delivery.getPassword() != null && passwordEncoder.matches(password, delivery.getPassword())) {
                return delivery;
            }
        }
        return null;
    }
    
    // Buscar por ID
    public Optional<Delivery> findById(Long id) {
        return deliveryRepository.findById(id);
    }
    
    // Buscar por número de documento
    public Optional<Delivery> findByDocumentNumber(String documentNumber) {
        return deliveryRepository.findByDocumentNumber(documentNumber);
    }
    
    // Obtener todos los deliveries
    public List<Delivery> findAll() {
        return deliveryRepository.findAll();
    }
    
    // Obtener deliveries por estado
    public List<Delivery> findByStatus(Delivery.DeliveryStatus status) {
        return deliveryRepository.findByStatus(status);
    }
    
    // Obtener deliveries activos y aprobados
    public List<Delivery> findActiveAndApproved() {
        return deliveryRepository.findActiveAndApprovedDeliveries();
    }
    
    // Obtener deliveries disponibles (online)
    public List<Delivery> findAvailableDeliveries() {
        return deliveryRepository.findAvailableDeliveries();
    }
    
    // Cambiar estado online/offline
    public Delivery updateOnlineStatus(Long deliveryId, Boolean isOnline) {
        Optional<Delivery> deliveryOpt = deliveryRepository.findById(deliveryId);
        if (deliveryOpt.isPresent()) {
            Delivery delivery = deliveryOpt.get();
            delivery.setIsOnline(isOnline);
            delivery.setUpdatedAt(LocalDateTime.now());
            return deliveryRepository.save(delivery);
        }
        return null;
    }
    
    // Aprobar delivery
    public Delivery approveDelivery(Long deliveryId) {
        Optional<Delivery> deliveryOpt = deliveryRepository.findById(deliveryId);
        if (deliveryOpt.isPresent()) {
            Delivery delivery = deliveryOpt.get();
            delivery.setStatus(Delivery.DeliveryStatus.APPROVED);
            delivery.setUpdatedAt(LocalDateTime.now());
            return deliveryRepository.save(delivery);
        }
        return null;
    }
    
    // Rechazar delivery
    public Delivery rejectDelivery(Long deliveryId) {
        Optional<Delivery> deliveryOpt = deliveryRepository.findById(deliveryId);
        if (deliveryOpt.isPresent()) {
            Delivery delivery = deliveryOpt.get();
            delivery.setStatus(Delivery.DeliveryStatus.REJECTED);
            delivery.setUpdatedAt(LocalDateTime.now());
            return deliveryRepository.save(delivery);
        }
        return null;
    }
    
    // Suspender delivery
    public Delivery suspendDelivery(Long deliveryId) {
        Optional<Delivery> deliveryOpt = deliveryRepository.findById(deliveryId);
        if (deliveryOpt.isPresent()) {
            Delivery delivery = deliveryOpt.get();
            delivery.setStatus(Delivery.DeliveryStatus.SUSPENDED);
            delivery.setIsOnline(false);
            delivery.setUpdatedAt(LocalDateTime.now());
            return deliveryRepository.save(delivery);
        }
        return null;
    }
    
    // Actualizar calificación
    public Delivery updateRating(Long deliveryId, Double rating) {
        Optional<Delivery> deliveryOpt = deliveryRepository.findById(deliveryId);
        if (deliveryOpt.isPresent()) {
            Delivery delivery = deliveryOpt.get();
            delivery.setRating(rating);
            delivery.setUpdatedAt(LocalDateTime.now());
            return deliveryRepository.save(delivery);
        }
        return null;
    }
    
    // Incrementar contador de entregas
    public Delivery incrementDeliveryCount(Long deliveryId) {
        Optional<Delivery> deliveryOpt = deliveryRepository.findById(deliveryId);
        if (deliveryOpt.isPresent()) {
            Delivery delivery = deliveryOpt.get();
            delivery.setTotalDeliveries(delivery.getTotalDeliveries() + 1);
            delivery.setUpdatedAt(LocalDateTime.now());
            return deliveryRepository.save(delivery);
        }
        return null;
    }
    
    // Validar login
    public Delivery validateLogin(String email, String password) {
        Optional<Delivery> deliveryOpt = findByEmail(email);
        if (deliveryOpt.isPresent()) {
            Delivery delivery = deliveryOpt.get();
            if (password != null && delivery.getPassword() != null && passwordEncoder.matches(password, delivery.getPassword()) && delivery.getIsActive() && delivery.isApproved()) {
                return delivery;
            }
        }
        return null;
    }
    
    // Verificar si existe por email
    public boolean existsByEmail(String email) {
        return deliveryRepository.existsByEmail(email);
    }
    
    // Verificar si existe por documento
    public boolean existsByDocumentNumber(String documentNumber) {
        return deliveryRepository.existsByDocumentNumber(documentNumber);
    }
    
    // Contar solicitudes pendientes
    public Long countPendingApprovals() {
        return deliveryRepository.countPendingApprovals();
    }
    
    // Crear delivery de prueba
    public void createTestDelivery() {
        if (!existsByEmail("delivery@test.com")) {
            Delivery testDelivery = new Delivery(
                "Carlos",
                "Repartidor", 
                "delivery@test.com",
                "123456",
                "999888777",
                "Av. Arequipa 123, Lima",
                "DNI",
                "12345678",
                "MOTO",
                "ABC-123",
                "Q12345678"
            );
            // Aprobarlo automáticamente para pruebas
            testDelivery.setStatus(Delivery.DeliveryStatus.APPROVED);
            testDelivery.setIsActive(true);
            // save() ahora codifica la contraseña automáticamente
            save(testDelivery);
        }
    }
}
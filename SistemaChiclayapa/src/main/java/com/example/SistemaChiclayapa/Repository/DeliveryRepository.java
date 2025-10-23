package com.example.SistemaChiclayapa.Repository;

import com.example.SistemaChiclayapa.Model.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    
    Optional<Delivery> findByEmail(String email);
    
    Optional<Delivery> findByDocumentNumber(String documentNumber);
    
    List<Delivery> findByStatus(Delivery.DeliveryStatus status);
    
    List<Delivery> findByIsOnline(Boolean isOnline);
    
    List<Delivery> findByIsActiveAndStatus(Boolean isActive, Delivery.DeliveryStatus status);
    
    @Query("SELECT d FROM Delivery d WHERE d.isActive = true AND d.status = 'APPROVED'")
    List<Delivery> findActiveAndApprovedDeliveries();
    
    @Query("SELECT d FROM Delivery d WHERE d.isActive = true AND d.status = 'APPROVED' AND d.isOnline = true")
    List<Delivery> findAvailableDeliveries();
    
    @Query("SELECT COUNT(d) FROM Delivery d WHERE d.status = 'PENDING'")
    Long countPendingApprovals();
    
    boolean existsByEmail(String email);
    
    boolean existsByDocumentNumber(String documentNumber);
}
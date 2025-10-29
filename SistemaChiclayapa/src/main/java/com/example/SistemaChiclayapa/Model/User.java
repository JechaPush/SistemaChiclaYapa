package com.example.SistemaChiclayapa.Model;

import com.example.SistemaChiclayapa.Validation.MinAge;
import com.example.SistemaChiclayapa.Validation.StrongPassword;
import com.example.SistemaChiclayapa.Validation.ValidPhone;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank
    @Size(max = 100)
    @Column(nullable = false)
    private String name;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false)
    private String lastName;

    @NotBlank
    @Email
    @Size(max = 150)
    @Column(nullable = false, unique = true)
    private String email;

    @NotBlank
    @Size(min = 8)
    @StrongPassword
    @Column(nullable = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;
    
    @ValidPhone
    private String phone;
    
    private String address;
    
    @MinAge(value = 18, message = "Debes tener al menos 18 años para registrarte")
    private LocalDate birthdate;
    private String gender;
    private String avatar;
    
   
    @Column(name = "enabled")
    private Boolean enabled = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role = UserRole.CUSTOMER;
    
    // Campo para el estado de aprobación)
    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status")
    private ApprovalStatus approvalStatus = ApprovalStatus.PENDING;
    
    public enum ApprovalStatus {
        PENDING,    // Pendiente de aprobación
        APPROVED,   // Aprobado
        REJECTED    // Rechazado
    }
    /*Un usuario puede tener muchas órdenes*/
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Order> orders = new ArrayList<>();
    
    public enum UserRole {
        CUSTOMER,     // Cliente
        DELIVERY,     // Repartidor
        RESTAURANT,   // Restaurante
        ADMIN         // Administrador
    }

    // Constructors
    public User() {}

    public User(String name, String lastName, String email, String password) {
        this.name = name;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public LocalDate getBirthdate() { return birthdate; }
    public void setBirthdate(LocalDate birthdate) { this.birthdate = birthdate; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }

    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }

    public List<Order> getOrders() { return orders; }
    public void setOrders(List<Order> orders) { this.orders = orders; }
    
    public ApprovalStatus getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(ApprovalStatus approvalStatus) { this.approvalStatus = approvalStatus; }
    
    // Métodos de utilidad para roles
    public boolean isCustomer() { return role == UserRole.CUSTOMER; }
    public boolean isDelivery() { return role == UserRole.DELIVERY; }
    public boolean isRestaurant() { return role == UserRole.RESTAURANT; }
    public boolean isAdmin() { return role == UserRole.ADMIN; }
    
    // Métodos de utilidad para estado de aprobación
    public boolean isPending() { return approvalStatus == ApprovalStatus.PENDING; }
    public boolean isApproved() { return approvalStatus == ApprovalStatus.APPROVED; }
    public boolean isRejected() { return approvalStatus == ApprovalStatus.REJECTED; }
}
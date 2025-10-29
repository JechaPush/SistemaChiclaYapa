package com.example.SistemaChiclayapa.Model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import com.example.SistemaChiclayapa.Validation.ValidRUC;
import java.time.LocalDate;

@Entity
@Table(name = "restaurants")
public class Restaurant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "El nombre del negocio es obligatorio")
    @Size(min = 2, max = 150, message = "El nombre debe tener entre 2 y 150 caracteres")
    @Column(nullable = false)
    private String businessName;
    
    @NotBlank(message = "El RUC es obligatorio")
    @ValidRUC(message = "RUC inválido. Debe tener 11 dígitos y comenzar con 10, 15 o 20")
    @Column(nullable = false)
    private String ruc;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false)
    private String password;
    
    @Column(nullable = false)
    private String ownerName;
    
    @Column(nullable = false)
    private String ownerLastName;
    
    private String phone;
    private String address;
    private String category;
    private String description;
    private String businessHours;
    private Boolean active = false; // Por defecto inactivo hasta que se apruebe
    private LocalDate registrationDate = LocalDate.now();

    // Constructors
    public Restaurant() {}

    public Restaurant(String businessName, String ruc, String email, String password, 
                     String ownerName, String ownerLastName) {
        this.businessName = businessName;
        this.ruc = ruc;
        this.email = email;
        this.password = password;
        this.ownerName = ownerName;
        this.ownerLastName = ownerLastName;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBusinessName() { return businessName; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }

    public String getRuc() { return ruc; }
    public void setRuc(String ruc) { this.ruc = ruc; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }

    public String getOwnerLastName() { return ownerLastName; }
    public void setOwnerLastName(String ownerLastName) { this.ownerLastName = ownerLastName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getBusinessHours() { return businessHours; }
    public void setBusinessHours(String businessHours) { this.businessHours = businessHours; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public LocalDate getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(LocalDate registrationDate) { this.registrationDate = registrationDate; }
}
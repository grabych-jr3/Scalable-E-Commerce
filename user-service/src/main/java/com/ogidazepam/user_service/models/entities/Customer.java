package com.ogidazepam.user_service.models.entities;

import com.ogidazepam.user_service.models.enums.UserRole;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "customer")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Email(message = "Login must be an email type")
    @NotBlank(message = "Email is required")
    @Column(name = "email", nullable = false, unique = true, length = 35)
    private String email;

    @NotBlank(message = "Password is required")
    @Column(name = "password", nullable = false, length = 80)
    private String password;

    @Column(name = "role", length = 2, columnDefinition = "varchar(2)")
    private UserRole role;

    @Column(name = "first_name", length = 20)
    private String firstName;

    @Column(name = "last_name", length = 20)
    private String lastName;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    public Customer(String email, String password, String firstName, String lastName) {
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
    }
}

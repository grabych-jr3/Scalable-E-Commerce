package com.ogidazepam.payment_service.models.entities;

import com.ogidazepam.payment_service.models.enums.PaymentStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Customer name is required")
    @Email(message = "The field must be an email type")
    @Column(name = "customer_name", nullable = false, length = 30)
    private String customerName;

    @NotBlank(message = "Checkout id is required")
    @Column(name = "checkout_id", length = 100, nullable = false)
    private String checkoutId;

    @NotNull(message = "Order id is required")
    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "payment_status", length = 2, columnDefinition = "varchar(2)")
    private PaymentStatus paymentStatus;

    @Min(value = 0, message = "Total amount can't be negative")
    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;

    @NotBlank(message = "Currency is required")
    @Column(name = "currency", length = 5, nullable = false)
    private String currency;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}

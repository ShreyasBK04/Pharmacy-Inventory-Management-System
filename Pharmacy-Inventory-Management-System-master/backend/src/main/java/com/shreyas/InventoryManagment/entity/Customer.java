package com.shreyas.InventoryManagment.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "customers", indexes = {
        @Index(name = "idx_cust_phone", columnList = "phone"),
        @Index(name = "idx_cust_name",  columnList = "name")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer customerId;

    @Column(nullable = false, length = 100)
    private String name;

    /** Mobile number — used as the primary lookup key at the counter. */
    @Column(unique = true, length = 15)
    private String phone;

    @Column(length = 100)
    private String email;

    @Column(length = 255)
    private String address;

    /**
     * Loyalty points balance.
     * Simple scheme: 1 point per ₹100 spent (rounded down).
     * Future: redeem 100 points = ₹10 discount.
     */
    @Column(nullable = false)
    @Builder.Default
    private Integer loyaltyPoints = 0;

    /** Running total of all purchases — used for tier upgrades, reports etc. */
    @Column(nullable = false, precision = 12, scale = 2)
    @Builder.Default
    private java.math.BigDecimal totalPurchaseAmount = java.math.BigDecimal.ZERO;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (loyaltyPoints == null)        loyaltyPoints = 0;
        if (totalPurchaseAmount == null)  totalPurchaseAmount = java.math.BigDecimal.ZERO;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
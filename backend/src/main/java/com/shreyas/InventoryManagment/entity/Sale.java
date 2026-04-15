package com.shreyas.InventoryManagment.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "sales", indexes = {
        @Index(name = "idx_date",     columnList = "sale_date"),
        @Index(name = "idx_user",     columnList = "user_id"),
        @Index(name = "idx_customer", columnList = "customer_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"user", "customer"})
@EqualsAndHashCode(exclude = {"user", "customer"})
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer saleId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** Optional — walk-in sales have no customer record. */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(nullable = false)
    private LocalDateTime saleDate;

    /** Sum of line subtotals before GST. */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotalAmount;

    /** Total GST across all line items. */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalGstAmount;

    /** Grand total = subtotalAmount + totalGstAmount. */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @PrePersist
    protected void onCreate() {
        if (saleDate == null)         saleDate = LocalDateTime.now();
        if (subtotalAmount == null)   subtotalAmount = BigDecimal.ZERO;
        if (totalGstAmount == null)   totalGstAmount = BigDecimal.ZERO;
    }
}
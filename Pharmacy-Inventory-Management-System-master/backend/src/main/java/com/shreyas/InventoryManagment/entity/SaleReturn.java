package com.shreyas.InventoryManagment.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "sale_returns", indexes = {
        @Index(name = "idx_return_sale",     columnList = "sale_id"),
        @Index(name = "idx_return_date",     columnList = "return_date"),
        @Index(name = "idx_return_customer", columnList = "customer_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"originalSale", "customer", "processedBy"})
@EqualsAndHashCode(exclude = {"originalSale", "customer", "processedBy"})
public class SaleReturn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer returnId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sale_id", nullable = false)
    private Sale originalSale;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "processed_by_user_id", nullable = false)
    private User processedBy;

    @Column(nullable = false)
    private LocalDateTime returnDate;

    @Column(length = 255)
    private String reason;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal refundAmount;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal refundGstAmount;

    @Column(nullable = false)
    @Builder.Default
    private Integer loyaltyPointsDeducted = 0;

    @OneToMany(mappedBy = "saleReturn", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SaleReturnItem> returnItems;

    @PrePersist
    protected void onCreate() {
        if (returnDate == null)            returnDate = LocalDateTime.now();
        if (loyaltyPointsDeducted == null) loyaltyPointsDeducted = 0;
    }
}
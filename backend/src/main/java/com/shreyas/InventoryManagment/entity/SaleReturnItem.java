package com.shreyas.InventoryManagment.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "sale_return_items", indexes = {
        @Index(name = "idx_ret_item_return",   columnList = "return_id"),
        @Index(name = "idx_ret_item_saleitem", columnList = "sale_item_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "saleReturn")
@EqualsAndHashCode(exclude = "saleReturn")
public class SaleReturnItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer returnItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "return_id", nullable = false)
    private SaleReturn saleReturn;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "sale_item_id", nullable = false)
    private SaleItem originalSaleItem;

    @Column(nullable = false)
    private Integer quantityReturned;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal gstRate;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal refundSubtotal;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal refundGstAmount;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal refundTotal;
}
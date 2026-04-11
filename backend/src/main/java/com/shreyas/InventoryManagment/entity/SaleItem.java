package com.shreyas.InventoryManagment.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "sale_items", indexes = {
        @Index(name = "idx_sale", columnList = "sale_id"),
        @Index(name = "idx_medicine", columnList = "medicine_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaleItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer saleItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sale_id", nullable = false)
    private Sale sale;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medicine_id", nullable = false)
    private Medicine medicine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batch_id", nullable = false)
    private Batch batch;

    @Column(nullable = false)
    private Integer quantitySold;

    /** Price per unit before GST. */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    /** GST rate in percent (e.g. 12.00). */
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal gstRate;

    /** GST amount for this line: subtotal × gstRate / 100. */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal gstAmount;

    /** unitPrice × quantitySold (pre-GST). */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    /** subtotal + gstAmount. */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotalWithGst;
}
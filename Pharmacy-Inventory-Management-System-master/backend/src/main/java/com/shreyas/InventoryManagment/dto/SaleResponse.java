package com.shreyas.InventoryManagment.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SaleResponse {

    private Integer saleId;
    private String soldBy;
    private LocalDateTime saleDate;

    /** Null for walk-in customers. */
    private Integer customerId;
    private String customerName;
    private String customerPhone;

    private BigDecimal subtotalAmount;
    private BigDecimal totalGstAmount;
    private BigDecimal totalAmount;

    private List<SaleItemResponse> items;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SaleItemResponse {
        private Integer saleItemId;
        private Integer medicineId;
        private String  medicineName;
        private String  batchNumber;
        private Integer quantitySold;
        private BigDecimal unitPrice;
        private BigDecimal gstRate;
        private BigDecimal gstAmount;
        private BigDecimal subtotal;
        private BigDecimal subtotalWithGst;
    }
}
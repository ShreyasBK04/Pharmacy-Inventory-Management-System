package com.shreyas.InventoryManagment.dto;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReturnResponse {

    private Integer returnId;
    private Integer originalSaleId;
    private String  processedBy;
    private LocalDateTime returnDate;
    private String  reason;

    private Integer customerId;
    private String  customerName;

    private BigDecimal refundSubtotal;
    private BigDecimal refundGstAmount;
    private BigDecimal refundAmount;

    private Integer loyaltyPointsDeducted;

    private List<ReturnItemResponse> items;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReturnItemResponse {
        private Integer returnItemId;
        private Integer saleItemId;
        private Integer medicineId;
        private String  medicineName;
        private String  batchNumber;
        private Integer quantityReturned;
        private BigDecimal unitPrice;
        private BigDecimal gstRate;
        private BigDecimal refundSubtotal;
        private BigDecimal refundGstAmount;
        private BigDecimal refundTotal;
    }
}
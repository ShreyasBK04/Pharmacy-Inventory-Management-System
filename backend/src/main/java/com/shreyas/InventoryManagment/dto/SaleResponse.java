package com.shreyas.InventoryManagment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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

    /** Sum of all item subtotals (pre-GST). */
    private BigDecimal subtotalAmount;

    /** Sum of GST across all items. */
    private BigDecimal totalGstAmount;

    /** subtotalAmount + totalGstAmount — the amount the customer actually pays. */
    private BigDecimal totalAmount;

    private List<SaleItemResponse> items;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SaleItemResponse {
        private Integer saleItemId;
        private Integer medicineId;
        private String medicineName;
        private String batchNumber;
        private Integer quantitySold;

        /** Price per unit before GST. */
        private BigDecimal unitPrice;

        /** GST rate applied (e.g. 12.00 means 12%). */
        private BigDecimal gstRate;

        /** GST amount for this line: subtotal × gstRate / 100. */
        private BigDecimal gstAmount;

        /** unitPrice × quantitySold (pre-GST). */
        private BigDecimal subtotal;

        /** subtotal + gstAmount. */
        private BigDecimal subtotalWithGst;
    }
}
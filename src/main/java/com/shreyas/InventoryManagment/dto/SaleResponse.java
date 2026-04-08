package com.shreyas.InventoryManagment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SaleResponse {

    private Integer saleId;
    private String soldBy;
    private LocalDateTime saleDate;
    private BigDecimal totalAmount;
    private List<SaleItemResponse> items;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SaleItemResponse {
        private Integer saleItemId;
        private Integer medicineId;
        private String medicineName;
        private String batchNumber;
        private Integer quantitySold;
        private BigDecimal unitPrice;
        private BigDecimal subtotal;
    }
}
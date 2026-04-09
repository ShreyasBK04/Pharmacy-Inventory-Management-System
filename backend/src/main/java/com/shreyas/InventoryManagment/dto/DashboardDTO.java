
package com.shreyas.InventoryManagment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardDTO {

    private long totalMedicines;
    private long lowStockCount;
    private long expiringIn30DaysCount;
    private long expiredBatchCount;
    private BigDecimal totalInventoryValue;
    private long todaySaleCount;
    private BigDecimal todaySaleAmount;
    private long activeAlertCount;
}
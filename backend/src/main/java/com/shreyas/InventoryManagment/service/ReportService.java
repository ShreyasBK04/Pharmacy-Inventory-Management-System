package com.shreyas.InventoryManagment.service;

import com.shreyas.InventoryManagment.Repository.*;
import com.shreyas.InventoryManagment.dto.DashboardDTO;
import com.shreyas.InventoryManagment.entity.Sale;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Slf4j
@Service
public class ReportService {

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private SaleRepository saleRepository;

    @Autowired
    private SaleItemRepository saleItemRepository;

    @Autowired
    private BatchRepository batchRepository;

    @Autowired
    private StockAlertRepository stockAlertRepository;

    public DashboardDTO getDashboardSummary() {
        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIDNIGHT);
        LocalDateTime todayEnd = LocalDateTime.now();

        long totalMedicines = medicineRepository.count();
        long lowStockCount = medicineRepository.findLowStockMedicines().size();

        LocalDate expiryThreshold30 = LocalDate.now().plusDays(30);
        long expiringIn30Days = batchRepository.findExpiringBatches(expiryThreshold30).size();
        long expiredBatches = batchRepository.findExpiredBatches().size();

        BigDecimal totalInventoryValue = medicineRepository.findAll().stream()
                .map(m -> m.getPrice().multiply(BigDecimal.valueOf(m.getQuantityInStock())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long todaySaleCount = saleRepository.countSalesByDateRange(todayStart, todayEnd);
        BigDecimal todaySaleAmount = saleRepository.sumAmountByDateRange(todayStart, todayEnd);

        long activeAlerts = stockAlertRepository.findByIsResolvedFalse().size();

        return DashboardDTO.builder()
                .totalMedicines(totalMedicines)
                .lowStockCount(lowStockCount)
                .expiringIn30DaysCount(expiringIn30Days)
                .expiredBatchCount(expiredBatches)
                .totalInventoryValue(totalInventoryValue)
                .todaySaleCount(todaySaleCount)
                .todaySaleAmount(todaySaleAmount != null ? todaySaleAmount : BigDecimal.ZERO)
                .activeAlertCount(activeAlerts)
                .build();
    }

    public List<Map<String, Object>> getTopSellingMedicines(int limit) {
        List<Object[]> results = saleItemRepository.findTopSellingMedicines(PageRequest.of(0, limit));
        List<Map<String, Object>> topMedicines = new ArrayList<>();

        for (Object[] row : results) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("medicineName", row[0]);
            entry.put("totalSold", row[1]);
            topMedicines.add(entry);
        }

        return topMedicines;
    }

    public Map<String, Object> getSalesSummary(LocalDateTime start, LocalDateTime end) {
        List<Sale> sales =
                saleRepository.findSalesByDateRangeList(start, end);

        BigDecimal total = sales.stream()
                .map(s -> s.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("startDate", start);
        summary.put("endDate", end);
        summary.put("totalTransactions", sales.size());
        summary.put("totalRevenue", total);

        return summary;
    }

    public Map<String, BigDecimal> getInventoryValueByCategory() {
        Map<String, BigDecimal> byCategory = new LinkedHashMap<>();

        medicineRepository.findAll().forEach(medicine -> {
            BigDecimal value = medicine.getPrice()
                    .multiply(BigDecimal.valueOf(medicine.getQuantityInStock()));
            byCategory.merge(medicine.getCategory(), value, BigDecimal::add);
        });

        return byCategory;
    }
}
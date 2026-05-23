package com.shreyas.InventoryManagment.service;

import com.shreyas.InventoryManagment.Repository.MedicineRepository;
import com.shreyas.InventoryManagment.Repository.BatchRepository;
import com.shreyas.InventoryManagment.Repository.StockAlertRepository;
import com.shreyas.InventoryManagment.entity.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
public class StockAlertService {

    @Autowired private MedicineRepository  medicineRepository;
    @Autowired private StockAlertRepository alertRepository;
    @Autowired private BatchRepository     batchRepository;
    @Autowired private AuditService        auditService;

    @Scheduled(fixedRate = 60000)
    public void runAlertChecks() {
        log.info("Running scheduled alert checks...");
        medicineRepository.findAll().forEach(this::checkAndCreateLowStockAlert);
        checkAndCreateExpiryAlerts(7);
    }

    public void checkAndCreateLowStockAlert(Medicine medicine) {
        if (medicine.getQuantityInStock() < medicine.getReorderLevel()) {
            boolean hasUnresolved = alertRepository.findByMedicineId(medicine.getMedicineId()).stream()
                    .anyMatch(a -> a.getAlertType() == AlertType.LOW_STOCK && !a.getIsResolved());
            if (!hasUnresolved) {
                StockAlert alert = StockAlert.builder()
                        .medicine(medicine).alertType(AlertType.LOW_STOCK)
                        .message("Stock level below reorder level. Current: "
                                + medicine.getQuantityInStock() + ", Required: " + medicine.getReorderLevel())
                        .isResolved(false).build();
                alertRepository.save(alert);
                log.info("Created LOW_STOCK alert for: {}", medicine.getName());
            }
        }
    }

    public void checkAndCreateExpiryAlerts(Integer days) {
        LocalDate threshold = LocalDate.now().plusDays(days);
        batchRepository.findExpiringBatches(threshold).forEach(batch -> {
            boolean hasAlert = alertRepository.findByMedicineId(batch.getMedicine().getMedicineId()).stream()
                    .anyMatch(a -> a.getAlertType() == AlertType.EXPIRY_WARNING && !a.getIsResolved());
            if (!hasAlert) {
                StockAlert alert = StockAlert.builder()
                        .medicine(batch.getMedicine()).alertType(AlertType.EXPIRY_WARNING)
                        .message("Batch " + batch.getBatchNumber() + " expires on " + batch.getExpiryDate())
                        .isResolved(false).build();
                alertRepository.save(alert);
            }
        });
    }

    public List<StockAlert> getActiveAlerts() {
        return alertRepository.findByIsResolvedFalse();
    }

    public List<StockAlert> getAlertsByType(AlertType alertType) {
        return alertRepository.findByAlertTypeAndIsResolvedFalse(alertType);
    }

    public List<StockAlert> getAlertsByMedicine(Integer medicineId) {
        return alertRepository.findByMedicineId(medicineId);
    }

    public void resolveAlert(Integer alertId, String actor) {
        StockAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Alert not found: " + alertId));
        alert.setIsResolved(true);
        alertRepository.save(alert);

        auditService.log(actor, "ALERT_RESOLVED", "StockAlert", alertId,
                "Resolved " + alert.getAlertType() + " alert for: " + alert.getMedicine().getName());
    }
}
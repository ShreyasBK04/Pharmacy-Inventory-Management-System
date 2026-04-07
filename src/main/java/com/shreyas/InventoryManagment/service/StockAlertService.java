package com.shreyas.InventoryManagment.service;

import com.shreyas.InventoryManagment.Reporitory.MedicineRepository;
import com.shreyas.InventoryManagment.entity.Medicine;
import com.shreyas.InventoryManagment.entity.StockAlert;
import com.shreyas.InventoryManagment.entity.AlertType;
import com.shreyas.InventoryManagment.entity.Batch;
import com.shreyas.InventoryManagment.Reporitory.StockAlertRepository;
import com.shreyas.InventoryManagment.Reporitory.BatchRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
public class StockAlertService {
    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private StockAlertRepository alertRepository;

    // ✅ ADD THIS METHOD HERE
    @Scheduled(fixedRate = 60000)
    public void runAlertChecks() {

        log.info("Running scheduled alert checks...");

        List<Medicine> medicines = medicineRepository.findAll();

        for (Medicine medicine : medicines) {
            checkAndCreateLowStockAlert(medicine);
        }

        checkAndCreateExpiryAlerts(7);
    }


    @Autowired
    private BatchRepository batchRepository;

    public void checkAndCreateLowStockAlert(Medicine medicine) {
        log.info("Checking low stock for medicine: {} (Current: {}, Required: {})",
                medicine.getName(), medicine.getQuantityInStock(), medicine.getReorderLevel());

        if (medicine.getQuantityInStock() < medicine.getReorderLevel()) {
            // Check if alert already exists and is unresolved
            List<StockAlert> existingAlerts = alertRepository.findByMedicineId(medicine.getMedicineId());
            boolean hasUnresolvedAlert = existingAlerts.stream()
                    .anyMatch(a -> a.getAlertType() == AlertType.LOW_STOCK && !a.getIsResolved());

            if (!hasUnresolvedAlert) {
                StockAlert alert = StockAlert.builder()
                        .medicine(medicine)
                        .alertType(AlertType.LOW_STOCK)
                        .message("Stock level is below reorder level. Current: " + medicine.getQuantityInStock() +
                                ", Required: " + medicine.getReorderLevel())
                        .isResolved(false)
                        .build();

                StockAlert savedAlert = alertRepository.save(alert);
                log.info("Created LOW_STOCK alert with ID: {} for medicine: {}",
                        savedAlert.getAlertId(), medicine.getName());
            } else {
                log.info("Alert already exists for medicine: {}", medicine.getName());
            }
        } else {
            log.info("Stock is sufficient for medicine: {}", medicine.getName());
        }
    }

    public void checkAndCreateExpiryAlerts(Integer days) {
        log.info("Checking for batches expiring within {} days", days);

        LocalDate expiryThreshold = LocalDate.now().plusDays(days);
        List<Batch> expiringBatches = batchRepository.findExpiringBatches(expiryThreshold);

        for (Batch batch : expiringBatches) {
            List<StockAlert> existingAlerts = alertRepository.findByMedicineId(batch.getMedicine().getMedicineId());
            boolean hasAlert = existingAlerts.stream()
                    .anyMatch(a -> a.getAlertType() == AlertType.EXPIRY_WARNING && !a.getIsResolved());

            if (!hasAlert) {
                StockAlert alert = StockAlert.builder()
                        .medicine(batch.getMedicine())
                        .alertType(AlertType.EXPIRY_WARNING)
                        .message("Batch " + batch.getBatchNumber() + " expires on " + batch.getExpiryDate())
                        .isResolved(false)
                        .build();

                alertRepository.save(alert);
                log.info("Created EXPIRY_WARNING alert for batch: {}", batch.getBatchNumber());
            }
        }
    }

    public List<StockAlert> getActiveAlerts() {
        log.info("Fetching all active alerts");
        List<StockAlert> alerts = alertRepository.findByIsResolvedFalse();
        log.info("Found {} active alerts", alerts.size());
        return alerts;
    }

    public List<StockAlert> getAlertsByType(AlertType alertType) {
        log.info("Fetching alerts of type: {}", alertType);
        List<StockAlert> alerts = alertRepository.findByAlertTypeAndIsResolvedFalse(alertType);
        log.info("Found {} {} alerts", alerts.size(), alertType);
        return alerts;
    }

    public List<StockAlert> getAlertsByMedicine(Integer medicineId) {
        log.info("Fetching alerts for medicine ID: {}", medicineId);
        List<StockAlert> alerts = alertRepository.findByMedicineId(medicineId);
        log.info("Found {} alerts for medicine {}", alerts.size(), medicineId);
        return alerts;
    }

    public void resolveAlert(Integer alertId) {
        log.info("Resolving alert with ID: {}", alertId);
        StockAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> {
                    log.error("Alert not found with ID: {}", alertId);
                    return new RuntimeException("Alert not found");
                });
        alert.setIsResolved(true);
        alertRepository.save(alert);
        log.info("Alert {} resolved successfully", alertId);
    }
}
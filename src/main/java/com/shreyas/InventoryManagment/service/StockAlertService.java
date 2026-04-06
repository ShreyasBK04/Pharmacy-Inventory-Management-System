package com.shreyas.InventoryManagment.service;

import com.shreyas.InventoryManagment.Reporitory.BatchRepository;
import com.shreyas.InventoryManagment.Reporitory.StockAlertRepository;
import com.shreyas.InventoryManagment.entity.AlertType;
import com.shreyas.InventoryManagment.entity.Medicine;
import com.shreyas.InventoryManagment.entity.StockAlert;
import com.shreyas.InventoryManagment.entity.Batch;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
public class StockAlertService {

    @Autowired
    private StockAlertRepository alertRepository;

    @Autowired
    private BatchRepository batchRepository;

    public void checkAndCreateLowStockAlert(Medicine medicine) {
        if (medicine.getQuantityInStock() < medicine.getReorderLevel()) {
            StockAlert alert = StockAlert.builder()
                    .medicine(medicine)
                    .alertType(AlertType.LOW_STOCK)
                    .message("Stock level is below reorder level. Current: " + medicine.getQuantityInStock() +
                            ", Required: " + medicine.getReorderLevel())
                    .isResolved(false)
                    .build();

            alertRepository.save(alert);
            log.info("Created LOW_STOCK alert for medicine: {}", medicine.getName());
        }
    }

    public void checkAndCreateExpiryAlerts(Integer days) {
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
        return alertRepository.findByIsResolvedFalse();
    }

    public List<StockAlert> getAlertsByType(AlertType alertType) {
        return alertRepository.findByAlertTypeAndIsResolvedFalse(alertType);
    }

    public List<StockAlert> getAlertsByMedicine(Integer medicineId) {
        return alertRepository.findByMedicineId(medicineId);
    }

    public void resolveAlert(Integer alertId) {
        StockAlert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new RuntimeException("Alert not found"));
        alert.setIsResolved(true);
        alertRepository.save(alert);
    }
}
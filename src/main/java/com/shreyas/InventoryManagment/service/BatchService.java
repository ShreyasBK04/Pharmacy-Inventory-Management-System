package com.shreyas.InventoryManagment.service;

import com.shreyas.InventoryManagment.Reporitory.BatchRepository;
import com.shreyas.InventoryManagment.Reporitory.MedicineRepository;
import com.shreyas.InventoryManagment.Reporitory.SupplierRepository;
import com.shreyas.InventoryManagment.dto.BatchDTO;
import com.shreyas.InventoryManagment.entity.Batch;
import com.shreyas.InventoryManagment.entity.Medicine;
import com.shreyas.InventoryManagment.exception.ResourceNotFoundException;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
public class BatchService {

    @Autowired
    private BatchRepository batchRepository;

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private MedicineService medicineService;

    public Batch addBatch(BatchDTO batchDTO) {
        Medicine medicine = medicineRepository.findById(batchDTO.getMedicineId())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found"));

        Batch batch = Batch.builder()
                .medicine(medicine)
                .batchNumber(batchDTO.getBatchNumber())
                .expiryDate(batchDTO.getExpiryDate())
                .quantity(batchDTO.getQuantity())
                .manufacturingDate(batchDTO.getManufacturingDate())
                .purchasePrice(batchDTO.getPurchasePrice())
                .build();

        if (batchDTO.getSupplierId() != null) {
            batch.setSupplier(supplierRepository.findById(batchDTO.getSupplierId()).orElse(null));
        }

        batch = batchRepository.save(batch);

        medicineService.increaseStock(batchDTO.getMedicineId(), batchDTO.getQuantity());

        return batch;
    }

    public Batch getBatchById(Integer batchId) {
        return batchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found with id: " + batchId));
    }

    public List<Batch> getBatchesByMedicine(Integer medicineId) {
        return batchRepository.findByMedicineId(medicineId);
    }

    public List<Batch> getExpiringBatches(Integer days) {
        LocalDate expiryThreshold = LocalDate.now().plusDays(days);
        return batchRepository.findExpiringBatches(expiryThreshold);
    }

    public List<Batch> getExpiredBatches() {
        return batchRepository.findExpiredBatches();
    }

    public void deleteBatch(Integer batchId) {
        Batch batch = getBatchById(batchId);
        medicineService.reduceStock(batch.getMedicine().getMedicineId(), batch.getQuantity());
        batchRepository.delete(batch);
    }
}
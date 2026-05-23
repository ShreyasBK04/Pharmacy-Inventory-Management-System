package com.shreyas.InventoryManagment.service;

import com.shreyas.InventoryManagment.dto.MedicineDTO;
import com.shreyas.InventoryManagment.entity.Medicine;
import com.shreyas.InventoryManagment.exception.ResourceNotFoundException;
import com.shreyas.InventoryManagment.Repository.MedicineRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Service
public class MedicineService {

    @Autowired private MedicineRepository medicineRepository;
    @Autowired private StockAlertService  stockAlertService;
    @Autowired private AuditService       auditService;

    @org.springframework.transaction.annotation.Transactional
    public Medicine addMedicine(MedicineDTO dto, String actor) {
        Medicine medicine = Medicine.builder()
                .name(dto.getName())
                .category(dto.getCategory())
                .manufacturer(dto.getManufacturer())
                .price(dto.getPrice())
                .quantityInStock(dto.getQuantityInStock())
                .reorderLevel(dto.getReorderLevel())
                .gstRate(dto.getGstRate() != null ? dto.getGstRate() : BigDecimal.valueOf(12))
                .build();

        medicine = medicineRepository.save(medicine);

        auditService.log(actor, "MEDICINE_CREATED", "Medicine", medicine.getMedicineId(),
                "Added medicine: " + medicine.getName() + " (₹" + medicine.getPrice() + ", GST " + medicine.getGstRate() + "%)",
                null, medicine);

        if (medicine.getQuantityInStock() < medicine.getReorderLevel())
            stockAlertService.checkAndCreateLowStockAlert(medicine);

        return medicine;
    }

    public Medicine updateMedicine(Integer id, MedicineDTO dto, String actor) {
        Medicine old = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found: " + id));

        // Snapshot before mutating
        String oldSnap = "name=" + old.getName() + ", price=" + old.getPrice()
                + ", stock=" + old.getQuantityInStock() + ", gst=" + old.getGstRate() + "%";

        old.setName(dto.getName());
        old.setCategory(dto.getCategory());
        old.setManufacturer(dto.getManufacturer());
        old.setPrice(dto.getPrice());
        old.setQuantityInStock(dto.getQuantityInStock());
        old.setReorderLevel(dto.getReorderLevel());
        old.setGstRate(dto.getGstRate() != null ? dto.getGstRate() : BigDecimal.valueOf(12));

        Medicine updated = medicineRepository.save(old);

        auditService.log(actor, "MEDICINE_UPDATED", "Medicine", updated.getMedicineId(),
                "Updated medicine: " + updated.getName(), oldSnap,
                "name=" + updated.getName() + ", price=" + updated.getPrice()
                        + ", stock=" + updated.getQuantityInStock() + ", gst=" + updated.getGstRate() + "%");

        if (updated.getQuantityInStock() < updated.getReorderLevel())
            stockAlertService.checkAndCreateLowStockAlert(updated);

        return updated;
    }

    public void deleteMedicine(Integer id, String actor) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found: " + id));

        auditService.log(actor, "MEDICINE_DELETED", "Medicine", id,
                "Deleted medicine: " + medicine.getName(), medicine, null);

        medicineRepository.delete(medicine);
    }

    public Medicine getMedicineById(Integer id) {
        return medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found: " + id));
    }

    public Page<Medicine> getAllMedicines(Pageable pageable) {
        return medicineRepository.findAll(pageable);
    }

    public Page<Medicine> searchMedicines(String keyword, Pageable pageable) {
        return medicineRepository.findByNameContainingIgnoreCase(keyword, pageable);
    }

    public Page<Medicine> getMedicinesByCategory(String category, Pageable pageable) {
        return medicineRepository.findByCategory(category, pageable);
    }

    public List<Medicine> getLowStockMedicines() {
        return medicineRepository.findLowStockMedicines();
    }

    public void reduceStock(Integer id, Integer quantity) {
        Medicine medicine = getMedicineById(id);
        if (medicine.getQuantityInStock() < quantity)
            throw new IllegalArgumentException("Insufficient stock for: " + medicine.getName());

        int before = medicine.getQuantityInStock();
        medicine.setQuantityInStock(before - quantity);
        medicine = medicineRepository.save(medicine);

        if (medicine.getQuantityInStock() < medicine.getReorderLevel())
            stockAlertService.checkAndCreateLowStockAlert(medicine);
    }

    public void increaseStock(Integer id, Integer quantity) {
        Medicine medicine = getMedicineById(id);
        medicine.setQuantityInStock(medicine.getQuantityInStock() + quantity);
        medicineRepository.save(medicine);
    }
}
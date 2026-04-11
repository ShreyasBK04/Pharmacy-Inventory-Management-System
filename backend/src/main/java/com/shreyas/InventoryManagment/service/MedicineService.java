package com.shreyas.InventoryManagment.service;

import com.shreyas.InventoryManagment.dto.MedicineDTO;
import com.shreyas.InventoryManagment.entity.Medicine;
import com.shreyas.InventoryManagment.exception.ResourceNotFoundException;
import com.shreyas.InventoryManagment.Reporitory.MedicineRepository;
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

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private StockAlertService stockAlertService;

    @org.springframework.transaction.annotation.Transactional
    public Medicine addMedicine(MedicineDTO dto) {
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

        if (medicine.getQuantityInStock() < medicine.getReorderLevel()) {
            stockAlertService.checkAndCreateLowStockAlert(medicine);
            log.info("Low stock alert created for medicine: {}", medicine.getName());
        }

        return medicine;
    }

    public Medicine updateMedicine(Integer medicineId, MedicineDTO dto) {
        Medicine medicine = medicineRepository.findById(medicineId)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with id: " + medicineId));

        medicine.setName(dto.getName());
        medicine.setCategory(dto.getCategory());
        medicine.setManufacturer(dto.getManufacturer());
        medicine.setPrice(dto.getPrice());
        medicine.setQuantityInStock(dto.getQuantityInStock());
        medicine.setReorderLevel(dto.getReorderLevel());
        medicine.setGstRate(dto.getGstRate() != null ? dto.getGstRate() : BigDecimal.valueOf(12));

        medicine = medicineRepository.save(medicine);

        if (medicine.getQuantityInStock() < medicine.getReorderLevel()) {
            stockAlertService.checkAndCreateLowStockAlert(medicine);
        }

        return medicine;
    }

    public Medicine getMedicineById(Integer medicineId) {
        return medicineRepository.findById(medicineId)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with id: " + medicineId));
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

    public void deleteMedicine(Integer medicineId) {
        Medicine medicine = medicineRepository.findById(medicineId)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with id: " + medicineId));
        medicineRepository.delete(medicine);
    }

    public void reduceStock(Integer medicineId, Integer quantity) {
        Medicine medicine = getMedicineById(medicineId);

        if (medicine.getQuantityInStock() < quantity) {
            throw new IllegalArgumentException("Insufficient stock for medicine: " + medicine.getName());
        }

        medicine.setQuantityInStock(medicine.getQuantityInStock() - quantity);
        medicine = medicineRepository.save(medicine);

        if (medicine.getQuantityInStock() < medicine.getReorderLevel()) {
            stockAlertService.checkAndCreateLowStockAlert(medicine);
            log.info("Low stock alert triggered after stock reduction for: {}", medicine.getName());
        }
    }

    public void increaseStock(Integer medicineId, Integer quantity) {
        Medicine medicine = getMedicineById(medicineId);
        medicine.setQuantityInStock(medicine.getQuantityInStock() + quantity);
        medicineRepository.save(medicine);
    }
}
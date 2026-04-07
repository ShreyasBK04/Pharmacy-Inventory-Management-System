package com.shreyas.InventoryManagment.service;

import com.shreyas.InventoryManagment.dto.MedicineDTO;
import com.shreyas.InventoryManagment.entity.Medicine;
import com.shreyas.InventoryManagment.exception.ResourceNotFoundException;
import com.shreyas.InventoryManagment.Reporitory.MedicineRepository;
import com.shreyas.InventoryManagment.service.StockAlertService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class MedicineService {

    @Autowired
    private MedicineRepository medicineRepository;

    @Autowired
    private StockAlertService stockAlertService;

    public Medicine addMedicine(MedicineDTO medicineDTO) {
        Medicine medicine = Medicine.builder()
                .name(medicineDTO.getName())
                .category(medicineDTO.getCategory())
                .manufacturer(medicineDTO.getManufacturer())
                .price(medicineDTO.getPrice())
                .quantityInStock(medicineDTO.getQuantityInStock())
                .reorderLevel(medicineDTO.getReorderLevel())
                .build();

        medicine = medicineRepository.save(medicine);

        // ✅ NEW: Check if alert needed after adding medicine
        if (medicine.getQuantityInStock() < medicine.getReorderLevel()) {
            stockAlertService.checkAndCreateLowStockAlert(medicine);
            log.info("Low stock alert created for medicine: {}", medicine.getName());
        }

        return medicine;
    }

    public Medicine updateMedicine(Integer medicineId, MedicineDTO medicineDTO) {
        Medicine medicine = medicineRepository.findById(medicineId)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine not found with id: " + medicineId));

        medicine.setName(medicineDTO.getName());
        medicine.setCategory(medicineDTO.getCategory());
        medicine.setManufacturer(medicineDTO.getManufacturer());
        medicine.setPrice(medicineDTO.getPrice());
        medicine.setQuantityInStock(medicineDTO.getQuantityInStock());
        medicine.setReorderLevel(medicineDTO.getReorderLevel());

        medicine = medicineRepository.save(medicine);

        // ✅ NEW: Check if alert needed after updating medicine
        if (medicine.getQuantityInStock() < medicine.getReorderLevel()) {
            stockAlertService.checkAndCreateLowStockAlert(medicine);
            log.info("Low stock alert created for medicine: {}", medicine.getName());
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
            log.info("Low stock alert created after stock reduction for: {}", medicine.getName());
        }
    }

    public void increaseStock(Integer medicineId, Integer quantity) {
        Medicine medicine = getMedicineById(medicineId);
        medicine.setQuantityInStock(medicine.getQuantityInStock() + quantity);
        medicineRepository.save(medicine);
    }
}
package com.shreyas.InventoryManagment.controller;

import com.shreyas.InventoryManagment.dto.ApiResponse;
import com.shreyas.InventoryManagment.dto.MedicineDTO;
import com.shreyas.InventoryManagment.entity.Medicine;
import com.shreyas.InventoryManagment.service.MedicineService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/medicines")
@CrossOrigin(origins = "*")
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    @GetMapping
    public ResponseEntity<ApiResponse> getAllMedicines(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Medicine> medicines = medicineService.getAllMedicines(pageable);
        return ResponseEntity.ok(ApiResponse.success("Medicines retrieved", medicines, 200));
    }

    @GetMapping("/{medicineId}")
    public ResponseEntity<ApiResponse> getMedicineById(@PathVariable Integer medicineId) {
        return ResponseEntity.ok(ApiResponse.success("Medicine retrieved",
                medicineService.getMedicineById(medicineId), 200));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse> searchMedicines(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Search results",
                medicineService.searchMedicines(keyword, PageRequest.of(page, size)), 200));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse> getMedicinesByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.success("Medicines by category",
                medicineService.getMedicinesByCategory(category, PageRequest.of(page, size)), 200));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse> getLowStockMedicines() {
        List<Medicine> medicines = medicineService.getLowStockMedicines();
        return ResponseEntity.ok(ApiResponse.success("Low stock medicines", medicines, 200));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse> addMedicine(
            @Valid @RequestBody MedicineDTO dto, Authentication auth) {
        Medicine medicine = medicineService.addMedicine(dto, auth.getName());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Medicine added", medicine, 201));
    }

    @PutMapping("/{medicineId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse> updateMedicine(
            @PathVariable Integer medicineId,
            @Valid @RequestBody MedicineDTO dto,
            Authentication auth) {
        Medicine medicine = medicineService.updateMedicine(medicineId, dto, auth.getName());
        return ResponseEntity.ok(ApiResponse.success("Medicine updated", medicine, 200));
    }

    @DeleteMapping("/{medicineId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deleteMedicine(
            @PathVariable Integer medicineId, Authentication auth) {
        medicineService.deleteMedicine(medicineId, auth.getName());
        return ResponseEntity.ok(ApiResponse.success("Medicine deleted", null, 200));
    }
}
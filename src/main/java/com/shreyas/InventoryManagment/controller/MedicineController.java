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
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Medicine> medicines = medicineService.getAllMedicines(pageable);
        return ResponseEntity.ok(ApiResponse.success("Medicines retrieved successfully", medicines, HttpStatus.OK.value()));
    }

    @GetMapping("/{medicineId}")
    public ResponseEntity<ApiResponse> getMedicineById(@PathVariable Integer medicineId) {
        Medicine medicine = medicineService.getMedicineById(medicineId);
        return ResponseEntity.ok(ApiResponse.success("Medicine retrieved successfully", medicine, HttpStatus.OK.value()));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse> searchMedicines(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Medicine> medicines = medicineService.searchMedicines(keyword, pageable);
        return ResponseEntity.ok(ApiResponse.success("Search results retrieved", medicines, HttpStatus.OK.value()));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse> getMedicinesByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Medicine> medicines = medicineService.getMedicinesByCategory(category, pageable);
        return ResponseEntity.ok(ApiResponse.success("Medicines by category retrieved", medicines, HttpStatus.OK.value()));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse> getLowStockMedicines() {
        List<Medicine> medicines = medicineService.getLowStockMedicines();
        return ResponseEntity.ok(ApiResponse.success("Low stock medicines retrieved", medicines, HttpStatus.OK.value()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse> addMedicine(@Valid @RequestBody MedicineDTO medicineDTO) {
        Medicine medicine = medicineService.addMedicine(medicineDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Medicine added successfully", medicine, HttpStatus.CREATED.value()));
    }

    @PutMapping("/{medicineId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse> updateMedicine(
            @PathVariable Integer medicineId,
            @Valid @RequestBody MedicineDTO medicineDTO) {
        Medicine medicine = medicineService.updateMedicine(medicineId, medicineDTO);
        return ResponseEntity.ok(ApiResponse.success("Medicine updated successfully", medicine, HttpStatus.OK.value()));
    }

    @DeleteMapping("/{medicineId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deleteMedicine(@PathVariable Integer medicineId) {
        medicineService.deleteMedicine(medicineId);
        return ResponseEntity.ok(ApiResponse.success("Medicine deleted successfully", null, HttpStatus.OK.value()));
    }
}
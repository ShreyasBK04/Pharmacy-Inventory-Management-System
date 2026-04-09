package com.shreyas.InventoryManagment.controller;

import com.shreyas.InventoryManagment.dto.ApiResponse;
import com.shreyas.InventoryManagment.dto.SupplierDTO;
import com.shreyas.InventoryManagment.entity.Supplier;
import com.shreyas.InventoryManagment.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/suppliers")
@CrossOrigin(origins = "*")
public class SupplierController {

    @Autowired
    private SupplierService supplierService;

    @GetMapping
    public ResponseEntity<ApiResponse> getAllSuppliers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Supplier> suppliers = supplierService.getAllSuppliers(pageable);
        return ResponseEntity.ok(ApiResponse.success("Suppliers retrieved successfully", suppliers, HttpStatus.OK.value()));
    }

    @GetMapping("/{supplierId}")
    public ResponseEntity<ApiResponse> getSupplierById(@PathVariable Integer supplierId) {
        Supplier supplier = supplierService.getSupplierById(supplierId);
        return ResponseEntity.ok(ApiResponse.success("Supplier retrieved successfully", supplier, HttpStatus.OK.value()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse> addSupplier(@Valid @RequestBody SupplierDTO supplierDTO) {
        Supplier supplier = supplierService.addSupplier(supplierDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Supplier added successfully", supplier, HttpStatus.CREATED.value()));
    }

    @PutMapping("/{supplierId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse> updateSupplier(
            @PathVariable Integer supplierId,
            @Valid @RequestBody SupplierDTO supplierDTO) {
        Supplier supplier = supplierService.updateSupplier(supplierId, supplierDTO);
        return ResponseEntity.ok(ApiResponse.success("Supplier updated successfully", supplier, HttpStatus.OK.value()));
    }

    @DeleteMapping("/{supplierId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deleteSupplier(@PathVariable Integer supplierId) {
        supplierService.deleteSupplier(supplierId);
        return ResponseEntity.ok(ApiResponse.success("Supplier deleted successfully", null, HttpStatus.OK.value()));
    }
}
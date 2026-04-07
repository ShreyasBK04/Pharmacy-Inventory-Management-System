package com.shreyas.InventoryManagment.controller;

import com.shreyas.InventoryManagment.dto.ApiResponse;
import com.shreyas.InventoryManagment.dto.BatchDTO;
import com.shreyas.InventoryManagment.entity.Batch;
import com.shreyas.InventoryManagment.service.BatchService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

        import java.util.List;

@RestController
@RequestMapping("/batches")
@CrossOrigin(origins = "*")
public class BatchController {

    @Autowired
    private BatchService batchService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse> addBatch(@Valid @RequestBody BatchDTO batchDTO) {
        Batch batch = batchService.addBatch(batchDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Batch added successfully", batch, HttpStatus.CREATED.value()));
    }

    @GetMapping("/{batchId}")
    public ResponseEntity<ApiResponse> getBatchById(@PathVariable Integer batchId) {
        Batch batch = batchService.getBatchById(batchId);
        return ResponseEntity.ok(ApiResponse.success("Batch retrieved successfully", batch, HttpStatus.OK.value()));
    }

    @GetMapping("/medicine/{medicineId}")
    public ResponseEntity<ApiResponse> getBatchesByMedicine(@PathVariable Integer medicineId) {
        List<Batch> batches = batchService.getBatchesByMedicine(medicineId);
        return ResponseEntity.ok(ApiResponse.success("Batches retrieved successfully", batches, HttpStatus.OK.value()));
    }

    @GetMapping("/expiring/{days}")
    public ResponseEntity<ApiResponse> getExpiringBatches(@PathVariable Integer days) {
        List<Batch> batches = batchService.getExpiringBatches(days);
        return ResponseEntity.ok(ApiResponse.success("Expiring batches retrieved", batches, HttpStatus.OK.value()));
    }

    @GetMapping("/expired")
    public ResponseEntity<ApiResponse> getExpiredBatches() {
        List<Batch> batches = batchService.getExpiredBatches();
        return ResponseEntity.ok(ApiResponse.success("Expired batches retrieved", batches, HttpStatus.OK.value()));
    }

    @DeleteMapping("/{batchId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deleteBatch(@PathVariable Integer batchId) {
        batchService.deleteBatch(batchId);
        return ResponseEntity.ok(ApiResponse.success("Batch deleted successfully", null, HttpStatus.OK.value()));
    }
}
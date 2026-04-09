package com.shreyas.InventoryManagment.controller;

import com.shreyas.InventoryManagment.dto.ApiResponse;
import com.shreyas.InventoryManagment.entity.AlertType;
import com.shreyas.InventoryManagment.entity.StockAlert;
import com.shreyas.InventoryManagment.service.StockAlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/alerts")
@CrossOrigin(origins = "*")
public class AlertController {

    @Autowired
    private StockAlertService alertService;

    @GetMapping
    public ResponseEntity<ApiResponse> getActiveAlerts() {
        List<StockAlert> alerts = alertService.getActiveAlerts();
        return ResponseEntity.ok(ApiResponse.success("Active alerts retrieved", alerts, HttpStatus.OK.value()));
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<ApiResponse> getAlertsByType(@PathVariable AlertType type) {
        List<StockAlert> alerts = alertService.getAlertsByType(type);
        return ResponseEntity.ok(ApiResponse.success("Alerts retrieved by type", alerts, HttpStatus.OK.value()));
    }

    @GetMapping("/medicine/{medicineId}")
    public ResponseEntity<ApiResponse> getAlertsByMedicine(@PathVariable Integer medicineId) {
        List<StockAlert> alerts = alertService.getAlertsByMedicine(medicineId);
        return ResponseEntity.ok(ApiResponse.success("Alerts retrieved for medicine", alerts, HttpStatus.OK.value()));
    }

    @PutMapping("/{alertId}/resolve")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse> resolveAlert(@PathVariable Integer alertId) {
        alertService.resolveAlert(alertId);
        return ResponseEntity.ok(ApiResponse.success("Alert resolved successfully", null, HttpStatus.OK.value()));
    }
}
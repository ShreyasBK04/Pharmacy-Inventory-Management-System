package com.shreyas.InventoryManagment.controller;

import com.shreyas.InventoryManagment.dto.ApiResponse;
import com.shreyas.InventoryManagment.entity.AlertType;
import com.shreyas.InventoryManagment.entity.StockAlert;
import com.shreyas.InventoryManagment.service.StockAlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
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
        return ResponseEntity.ok(ApiResponse.success("Active alerts retrieved", alerts, 200));
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<ApiResponse> getAlertsByType(@PathVariable AlertType type) {
        return ResponseEntity.ok(ApiResponse.success("Alerts by type", alertService.getAlertsByType(type), 200));
    }

    @GetMapping("/medicine/{medicineId}")
    public ResponseEntity<ApiResponse> getAlertsByMedicine(@PathVariable Integer medicineId) {
        return ResponseEntity.ok(ApiResponse.success("Alerts for medicine", alertService.getAlertsByMedicine(medicineId), 200));
    }

    @PutMapping("/{alertId}/resolve")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse> resolveAlert(@PathVariable Integer alertId, Authentication auth) {
        alertService.resolveAlert(alertId, auth.getName());
        return ResponseEntity.ok(ApiResponse.success("Alert resolved", null, 200));
    }
}
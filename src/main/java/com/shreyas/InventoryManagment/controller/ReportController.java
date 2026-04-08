package com.shreyas.InventoryManagment.controller;

import com.shreyas.InventoryManagment.dto.ApiResponse;
import com.shreyas.InventoryManagment.dto.DashboardDTO;
import com.shreyas.InventoryManagment.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse> getDashboard() {
        DashboardDTO dashboard = reportService.getDashboardSummary();
        return ResponseEntity.ok(ApiResponse.success("Dashboard data retrieved", dashboard, HttpStatus.OK.value()));
    }

    @GetMapping("/top-medicines")
    public ResponseEntity<ApiResponse> getTopMedicines(
            @RequestParam(defaultValue = "10") int limit) {
        List<Map<String, Object>> topMedicines = reportService.getTopSellingMedicines(limit);
        return ResponseEntity.ok(ApiResponse.success("Top medicines retrieved", topMedicines, HttpStatus.OK.value()));
    }

    @GetMapping("/sales-summary")
    public ResponseEntity<ApiResponse> getSalesSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        Map<String, Object> summary = reportService.getSalesSummary(start, end);
        return ResponseEntity.ok(ApiResponse.success("Sales summary retrieved", summary, HttpStatus.OK.value()));
    }

    @GetMapping("/inventory-value")
    public ResponseEntity<ApiResponse> getInventoryValueByCategory() {
        Map<String, BigDecimal> valueByCategory = reportService.getInventoryValueByCategory();
        return ResponseEntity.ok(ApiResponse.success("Inventory value retrieved", valueByCategory, HttpStatus.OK.value()));
    }
}
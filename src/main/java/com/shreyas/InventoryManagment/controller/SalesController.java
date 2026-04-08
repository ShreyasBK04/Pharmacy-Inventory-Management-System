package com.shreyas.InventoryManagment.controller;

import com.shreyas.InventoryManagment.dto.ApiResponse;
import com.shreyas.InventoryManagment.dto.CreateSaleRequest;
import com.shreyas.InventoryManagment.dto.SaleResponse;
import com.shreyas.InventoryManagment.entity.Sale;
import com.shreyas.InventoryManagment.service.SalesService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

        import java.time.LocalDateTime;

@RestController
@RequestMapping("/sales")
@CrossOrigin(origins = "*")
public class SalesController {

    @Autowired
    private SalesService salesService;

    @PostMapping
    public ResponseEntity<ApiResponse> createSale(
            @Valid @RequestBody CreateSaleRequest request,
            Authentication authentication) {
        String username = authentication.getName();
        SaleResponse sale = salesService.createSale(request, username);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Sale created successfully", sale, HttpStatus.CREATED.value()));
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getAllSales(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Sale> sales = salesService.getAllSales(pageable);
        return ResponseEntity.ok(ApiResponse.success("Sales retrieved successfully", sales, HttpStatus.OK.value()));
    }

    @GetMapping("/{saleId}")
    public ResponseEntity<ApiResponse> getSaleById(@PathVariable Integer saleId) {
        SaleResponse sale = salesService.getSaleById(saleId);
        return ResponseEntity.ok(ApiResponse.success("Sale retrieved successfully", sale, HttpStatus.OK.value()));
    }

    @GetMapping("/by-date-range")
    public ResponseEntity<ApiResponse> getSalesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Sale> sales = salesService.getSalesByDateRange(start, end, pageable);
        return ResponseEntity.ok(ApiResponse.success("Sales retrieved for date range", sales, HttpStatus.OK.value()));
    }
}
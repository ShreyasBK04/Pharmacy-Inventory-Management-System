package com.shreyas.InventoryManagment.controller;

import com.shreyas.InventoryManagment.dto.ApiResponse;
import com.shreyas.InventoryManagment.dto.CreateReturnRequest;
import com.shreyas.InventoryManagment.dto.ReturnResponse;
import com.shreyas.InventoryManagment.service.ReturnService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/returns")
@CrossOrigin(origins = "*")
public class ReturnController {

    @Autowired
    private ReturnService returnService;

    @PostMapping
    public ResponseEntity<ApiResponse> processReturn(
            @Valid @RequestBody CreateReturnRequest request,
            Authentication authentication) {
        try {
            ReturnResponse response = returnService.processReturn(request, authentication.getName());
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Return processed successfully", response, 201));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(ex.getMessage(), 400));
        }
    }

    @GetMapping("/{returnId}")
    public ResponseEntity<ApiResponse> getById(@PathVariable Integer returnId) {
        return ResponseEntity.ok(
                ApiResponse.success("Return retrieved", returnService.getReturnById(returnId), 200));
    }

    @GetMapping("/sale/{saleId}")
    public ResponseEntity<ApiResponse> getBySale(@PathVariable Integer saleId) {
        List<ReturnResponse> returns = returnService.getReturnsBySale(saleId);
        return ResponseEntity.ok(ApiResponse.success("Returns retrieved", returns, 200));
    }
}
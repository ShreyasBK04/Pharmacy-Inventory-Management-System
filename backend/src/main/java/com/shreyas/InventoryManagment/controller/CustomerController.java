package com.shreyas.InventoryManagment.controller;

import com.shreyas.InventoryManagment.dto.ApiResponse;
import com.shreyas.InventoryManagment.dto.CustomerDTO;
import com.shreyas.InventoryManagment.entity.Customer;
import com.shreyas.InventoryManagment.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@RestController
@RequestMapping("/customers")
@CrossOrigin(origins = "*")
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @GetMapping
    public ResponseEntity<ApiResponse> getAll(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false)    String search) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        Page<Customer> result = (search != null && !search.isBlank())
                ? customerService.search(search, pageable)
                : customerService.getAll(pageable);

        return ResponseEntity.ok(ApiResponse.success("Customers retrieved", result, 200));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(ApiResponse.success("Customer retrieved", customerService.getById(id), 200));
    }

    @GetMapping("/by-phone/{phone}")
    public ResponseEntity<ApiResponse> getByPhone(@PathVariable String phone) {
        Optional<Customer> customer = customerService.findByPhone(phone);
        if (customer.isEmpty())
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("No customer with phone " + phone, 404));
        return ResponseEntity.ok(ApiResponse.success("Customer found", customer.get(), 200));
    }

    @PostMapping
    public ResponseEntity<ApiResponse> create(@Valid @RequestBody CustomerDTO dto) {
        try {
            Customer customer = customerService.createCustomer(dto);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Customer added", customer, 201));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error(ex.getMessage(), 409));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> update(
            @PathVariable Integer id, @Valid @RequestBody CustomerDTO dto) {
        try {
            return ResponseEntity.ok(ApiResponse.success("Customer updated", customerService.updateCustomer(id, dto), 200));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error(ex.getMessage(), 409));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<ApiResponse> delete(@PathVariable Integer id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.ok(ApiResponse.success("Customer deleted", null, 200));
    }
}
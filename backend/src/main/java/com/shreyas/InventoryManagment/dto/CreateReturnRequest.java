package com.shreyas.InventoryManagment.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
        import lombok.Data;

import java.util.List;

@Data
public class CreateReturnRequest {

    @NotNull(message = "Original sale ID is required")
    private Integer saleId;

    @Size(max = 255)
    private String reason;

    @NotEmpty(message = "At least one item must be returned")
    @Valid
    private List<ReturnItemRequest> items;

    @Data
    public static class ReturnItemRequest {

        @NotNull(message = "saleItemId is required")
        private Integer saleItemId;

        @NotNull @Min(value = 1, message = "Quantity must be at least 1")
        private Integer quantityReturned;
    }
}
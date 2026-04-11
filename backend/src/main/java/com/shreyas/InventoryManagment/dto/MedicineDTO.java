package com.shreyas.InventoryManagment.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MedicineDTO {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Category is required")
    private String category;

    private String manufacturer;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.01", message = "Price must be greater than 0")
    private BigDecimal price;

    @NotNull(message = "Quantity is required")
    @Min(value = 0, message = "Quantity cannot be negative")
    private Integer quantityInStock;

    @NotNull(message = "Reorder level is required")
    @Min(value = 1, message = "Reorder level must be at least 1")
    private Integer reorderLevel;

    /**
     * GST rate in percent. Must be one of: 0, 5, 12, 18.
     * Defaults to 12 if not provided.
     */
    @DecimalMin(value = "0", message = "GST rate cannot be negative")
    @DecimalMax(value = "28", message = "GST rate cannot exceed 28%")
    private BigDecimal gstRate = BigDecimal.valueOf(12);
}
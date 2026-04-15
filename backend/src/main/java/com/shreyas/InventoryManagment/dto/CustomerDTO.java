package com.shreyas.InventoryManagment.dto;

import jakarta.validation.constraints.*;
        import lombok.Data;

@Data
public class CustomerDTO {

    @NotBlank(message = "Customer name is required")
    @Size(min = 2, max = 100)
    private String name;

    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter a valid 10-digit Indian mobile number")
    private String phone;

    @Email(message = "Enter a valid email address")
    private String email;

    @Size(max = 255)
    private String address;
}
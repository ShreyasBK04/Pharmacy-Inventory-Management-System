package com.shreyas.InventoryManagment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiResponse {
    private boolean success;
    private String message;
    private Object data;
    private int statusCode;

    public static ApiResponse success(String message, Object data, int statusCode) {
        return ApiResponse.builder()
                .success(true)
                .message(message)
                .data(data)
                .statusCode(statusCode)
                .build();
    }

    public static ApiResponse error(String message, int statusCode) {
        return ApiResponse.builder()
                .success(false)
                .message(message)
                .statusCode(statusCode)
                .build();
    }
}
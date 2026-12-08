package com.foodorder.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public final class OrderDtos {
    private OrderDtos() {
    }

    public record CreateOrderRequest(
            @NotBlank @Size(max = 100) String customerName,
            @NotBlank @Pattern(regexp = "^[6-9][0-9]{9}$", message = "must be a valid 10-digit mobile number")
            String mobileNumber,
            @NotBlank @Size(max = 500) String deliveryAddress,
            @NotEmpty @Valid List<OrderItemRequest> items
    ) {
    }

    public record OrderItemRequest(
            @NotBlank @Size(max = 100) String itemName,
            @Min(1) @Max(99) int quantity
    ) {
    }

    public record OrderResponse(
            Long id,
            String customerName,
            String mobileNumber,
            String deliveryAddress,
            BigDecimal totalAmount,
            String status,
            List<OrderItemResponse> items
    ) {
    }

    public record OrderItemResponse(
            String itemName,
            int quantity,
            BigDecimal price,
            BigDecimal subtotal
    ) {
    }

    public record ErrorResponse(String error) {
    }
}

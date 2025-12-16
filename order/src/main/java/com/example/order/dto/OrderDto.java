package com.example.order.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDto {

    private Long id;

    @NotNull(message = "Customer ID is mandatory")
    private Long customerId;

    private LocalDateTime orderDate;

    @NotNull(message = "Total amount is mandatory")
    private BigDecimal totalAmount;
}

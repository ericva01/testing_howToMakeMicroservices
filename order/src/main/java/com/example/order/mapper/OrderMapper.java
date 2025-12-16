package com.example.order.mapper;

import com.example.order.domain.Order;
import com.example.order.dto.OrderDto;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    public Order toEntity(OrderDto dto) {
        if (dto == null) {
            return null;
        }
        return Order.builder()
                .id(dto.getId())
                .customerId(dto.getCustomerId())
                .orderDate(dto.getOrderDate())
                .totalAmount(dto.getTotalAmount())
                .build();
    }

    public OrderDto toDto(Order entity) {
        if (entity == null) {
            return null;
        }
        return OrderDto.builder()
                .id(entity.getId())
                .customerId(entity.getCustomerId())
                .orderDate(entity.getOrderDate())
                .totalAmount(entity.getTotalAmount())
                .build();
    }
}

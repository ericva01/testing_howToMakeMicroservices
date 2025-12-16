package com.example.customer.mapper;

import com.example.customer.domain.Customer;
import com.example.customer.dto.CustomerDto;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public Customer toEntity(CustomerDto dto) {
        if (dto == null) {
            return null;
        }
        return Customer.builder()
                .id(dto.getId())
                .name(dto.getName())
                .email(dto.getEmail())
                .address(dto.getAddress())
                .build();
    }

    public CustomerDto toDto(Customer entity) {
        if (entity == null) {
            return null;
        }
        return CustomerDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .email(entity.getEmail())
                .address(entity.getAddress())
                .build();
    }
}

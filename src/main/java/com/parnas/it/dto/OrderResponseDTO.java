package com.parnas.it.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class OrderResponseDTO {
    private UUID id;
    private String customerName;
    private LocalDateTime orderDate;
    private String status;
    private List<OrderItemResponseDTO> items;
}

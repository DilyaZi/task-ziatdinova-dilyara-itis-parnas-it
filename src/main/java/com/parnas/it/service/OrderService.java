package com.parnas.it.service;

import com.parnas.it.dto.OrderCreateRequestDTO;
import com.parnas.it.dto.OrderResponseDTO;
import com.parnas.it.model.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface OrderService {
    OrderResponseDTO createOrder(OrderCreateRequestDTO request);
    Page<OrderResponseDTO> getOrders(OrderStatus status, Pageable pageable);
    OrderResponseDTO getOrderById(UUID id);
    OrderResponseDTO updateStatus(UUID id, OrderStatus status);
}
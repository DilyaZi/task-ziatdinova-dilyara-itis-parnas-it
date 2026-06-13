package com.parnas.it.controller;

import com.parnas.it.dto.OrderCreateRequestDTO;
import com.parnas.it.dto.OrderResponseDTO;
import com.parnas.it.model.OrderStatus;
import com.parnas.it.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders API", description = "Управление заказами")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создать новый заказ")
    public OrderResponseDTO createOrder(@Valid @RequestBody OrderCreateRequestDTO request) {
        return orderService.createOrder(request);
    }

    @GetMapping
    @Operation(summary = "Получить список заказов")
    public Page<OrderResponseDTO> getOrders(
            @RequestParam(required = false) OrderStatus status,
            @ParameterObject @PageableDefault(size = 10, sort = "orderDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return orderService.getOrders(status, pageable);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить заказ по ID")
    public OrderResponseDTO getOrderById(@PathVariable UUID id) {
        return orderService.getOrderById(id);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Обновить статус заказа")
    public OrderResponseDTO updateOrderStatus(@PathVariable UUID id, @RequestParam OrderStatus status) {
        return orderService.updateStatus(id, status);
    }
}
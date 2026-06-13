package com.parnas.it.service;

import com.parnas.it.config.RabbitConfig;
import com.parnas.it.dto.OrderCreateRequestDTO;
import com.parnas.it.dto.OrderCreatedEvent;
import com.parnas.it.dto.OrderResponseDTO;
import com.parnas.it.mapper.OrderMapper;
import com.parnas.it.model.Order;
import com.parnas.it.model.OrderItem;
import com.parnas.it.model.OrderStatus;
import com.parnas.it.repository.OrderRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final RabbitTemplate rabbitTemplate;

    @Override
    @Transactional
    public OrderResponseDTO createOrder(OrderCreateRequestDTO request) {
        Order order = orderMapper.toEntity(request);

        if (request.getItems() != null) {
            request.getItems().forEach(itemDto -> {
                OrderItem item = orderMapper.toItemEntity(itemDto);
                order.addItem(item);
            });
        }

        Order savedOrder = orderRepository.save(order);

        BigDecimal totalAmount = savedOrder.getItems().stream()
                .map(item -> item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        OrderCreatedEvent event = new OrderCreatedEvent(savedOrder.getId(), savedOrder.getCustomerName(), totalAmount);
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE_NAME, RabbitConfig.ROUTING_KEY, event);

        return orderMapper.toResponseDto(savedOrder);
    }

    @Override
    public Page<OrderResponseDTO> getOrders(OrderStatus status, Pageable pageable) {
        Page<Order> orders = (status != null)
                ? orderRepository.findByStatus(status, pageable)
                : orderRepository.findAll(pageable);
        return orders.map(orderMapper::toResponseDto);
    }

    @Override
    public OrderResponseDTO getOrderById(UUID id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заказ с ID " + id + " не найден"));
        return orderMapper.toResponseDto(order);
    }

    @Override
    @Transactional
    public OrderResponseDTO updateStatus(UUID id, OrderStatus status) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заказ с ID " + id + " не найден"));
        order.setStatus(status);
        return orderMapper.toResponseDto(orderRepository.save(order));
    }
}
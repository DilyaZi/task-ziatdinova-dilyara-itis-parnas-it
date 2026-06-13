package com.parnas.it.service;

import com.parnas.it.config.RabbitConfig;
import com.parnas.it.dto.OrderCreateRequestDTO;
import com.parnas.it.dto.OrderCreatedEvent;
import com.parnas.it.dto.OrderItemRequestDTO;
import com.parnas.it.dto.OrderResponseDTO;
import com.parnas.it.mapper.OrderMapper;
import com.parnas.it.model.Order;
import com.parnas.it.repository.OrderRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class OrderServiceUnitTest {

    @Mock
    private OrderRepository orderRepository;
    @Mock
    private RabbitTemplate rabbitTemplate;
    @Spy
    private OrderMapper orderMapper = OrderMapper.INSTANCE;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void shouldCreateOrderAndPublishEventSuccessfully() {
        OrderCreateRequestDTO request = new OrderCreateRequestDTO();
        request.setCustomerName("Liza Nedoriba");

        OrderItemRequestDTO itemDto = new OrderItemRequestDTO();
        itemDto.setProductName("Phone");
        itemDto.setQuantity(2);
        itemDto.setPrice(BigDecimal.valueOf(50000.00));
        request.setItems(List.of(itemDto));

        UUID expectedId = UUID.randomUUID();

        Mockito.when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(expectedId);
            if(order.getItems().get(0) != null) {
                order.getItems().get(0).setId(1L);
            }
            return order;
        });

        OrderResponseDTO response = orderService.createOrder(request);

        Assertions.assertNotNull(response);
        Assertions.assertEquals(expectedId, response.getId());
        Assertions.assertEquals("Liza Nedoriba", response.getCustomerName());
        Assertions.assertEquals("CREATED", response.getStatus());

        OrderCreatedEvent expectedEvent = new OrderCreatedEvent(expectedId, "Liza Nedoriba",
                BigDecimal.valueOf(100000.00));
        verify(rabbitTemplate, times(1)).convertAndSend(
                eq(RabbitConfig.EXCHANGE_NAME),
                eq(RabbitConfig.ROUTING_KEY),
                eq(expectedEvent)
        );
    }
}

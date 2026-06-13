package com.parnas.it.listener;

import com.parnas.it.config.RabbitConfig;
import com.parnas.it.dto.OrderCreatedEvent;
import com.parnas.it.model.OrderStatus;
import com.parnas.it.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderMessageListener {

    private final OrderRepository orderRepository;

    @RabbitListener(queues = RabbitConfig.QUEUE_NAME)
    @Transactional
    public void handleOrderCreated(OrderCreatedEvent event) {
        log.info("Получено событие для Order ID: {}, Total: {}", event.getOrderId(), event.getTotalAmount());

        orderRepository.findById(event.getOrderId()).ifPresent(order -> {
            order.setStatus(OrderStatus.PROCESSING);
            orderRepository.save(order);
            log.info("Статус заказа {} обновлен на PROCESSING", order.getId());
        });
    }
}

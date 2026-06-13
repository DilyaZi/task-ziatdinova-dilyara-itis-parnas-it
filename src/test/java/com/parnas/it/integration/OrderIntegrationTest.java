package com.parnas.it.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.parnas.it.dto.OrderCreateRequestDTO;
import com.parnas.it.dto.OrderItemRequestDTO;
import com.parnas.it.dto.OrderResponseDTO;
import com.parnas.it.model.Order;
import com.parnas.it.model.OrderStatus;
import com.parnas.it.repository.OrderRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.testcontainers.shaded.org.awaitility.Awaitility.await;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:postgresql://localhost:5433/parnas_it_db",
        "spring.datasource.username=postgres",
        "spring.datasource.password=postgres",
        "spring.rabbitmq.host=localhost",
        "spring.rabbitmq.port=5672"
})
class OrderIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testOrderCreationAndProcessingPipeline() throws Exception {

        OrderCreateRequestDTO request = new OrderCreateRequestDTO();
        request.setCustomerName("Test Aidarovich");

        OrderItemRequestDTO item = new OrderItemRequestDTO();
        item.setProductName("Keyboard");
        item.setQuantity(1);
        item.setPrice(BigDecimal.valueOf(1000.00));
        request.setItems(List.of(item));

        String jsonResponse = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        OrderResponseDTO responseDto = objectMapper.readValue(jsonResponse, OrderResponseDTO.class);
        UUID createdOrderId = responseDto.getId();

        Assertions.assertNotNull(createdOrderId);

        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
            Order processedOrder = orderRepository.findById(createdOrderId)
                    .orElseThrow(() -> new AssertionError("Заказ не найден в БД"));
            Assertions.assertEquals(OrderStatus.PROCESSING, processedOrder.getStatus());
        });

        BigDecimal totalSpent = orderRepository.calculateTotalSpentByCustomer("Test Aidarovich");
        Assertions.assertEquals(0, BigDecimal.valueOf(1000.00).compareTo(totalSpent));
    }
}

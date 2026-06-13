package com.parnas.it.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class OrderCreateRequestDTO {
    @NotBlank(message = "Имя клиента не должно быть пустым")
    private String customerName;

    @NotEmpty(message = "Заказ должен содержать хотя бы один товар")
    @Valid
    private List<OrderItemRequestDTO> items;
}

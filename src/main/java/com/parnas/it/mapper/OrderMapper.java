package com.parnas.it.mapper;

import com.parnas.it.dto.OrderCreateRequestDTO;
import com.parnas.it.dto.OrderItemRequestDTO;
import com.parnas.it.dto.OrderResponseDTO;
import com.parnas.it.model.Order;
import com.parnas.it.model.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrderMapper {
    OrderMapper INSTANCE = Mappers.getMapper(OrderMapper.class);

    OrderResponseDTO toResponseDto(Order order);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "orderDate", expression = "java(java.time.LocalDateTime.now())")
    @Mapping(target = "status", constant = "CREATED")
    @Mapping(target = "items", ignore = true)
    Order toEntity(OrderCreateRequestDTO dto);

    OrderItem toItemEntity(OrderItemRequestDTO dto);
}

package com.parnas.it.repository;

import com.parnas.it.model.Order;
import com.parnas.it.model.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.UUID;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {

    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    @Query("SELECT SUM(oi.price * oi.quantity) " +
            "FROM Order o JOIN o.items oi " +
            "WHERE o.customerName = :customerName")
    BigDecimal calculateTotalSpentByCustomer(@Param("customerName") String customerName);
}

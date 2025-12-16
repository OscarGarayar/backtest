package com.bambinos.central.orders.infrastructure.persistence.jpa;

import com.bambinos.central.orders.domain.model.aggregates.Order;
import com.bambinos.central.orders.domain.model.valueobjects.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Page<Order> findByCustomerId(Long customerId, Pageable pageable);
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
    List<Order> findByCustomerIdAndStatus(Long customerId, OrderStatus status);
}

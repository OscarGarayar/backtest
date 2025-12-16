package com.bambinos.central.orders.domain.services;

import com.bambinos.central.orders.domain.model.aggregates.Order;
import com.bambinos.central.orders.domain.model.entities.OrderLine;
import com.bambinos.central.orders.domain.model.valueobjects.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface OrderQueryService {
    Optional<Order> getById(Long orderId);
    Page<Order> getByCustomerId(Long customerId, Pageable pageable);
    Page<Order> getByStatus(OrderStatus status, Pageable pageable);
    Page<OrderLine> getLinesByVariant(Long variantId, Pageable pageable);
}

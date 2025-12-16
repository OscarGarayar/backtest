package com.bambinos.central.orders.application.internal.queryservice;

import com.bambinos.central.orders.domain.model.aggregates.Order;
import com.bambinos.central.orders.domain.model.entities.OrderLine;
import com.bambinos.central.orders.domain.model.valueobjects.OrderStatus;
import com.bambinos.central.orders.domain.services.OrderQueryService;
import com.bambinos.central.orders.infrastructure.persistence.jpa.OrderLineRepository;
import com.bambinos.central.orders.infrastructure.persistence.jpa.OrderRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class OrderQueryServiceImpl implements OrderQueryService {

    private final OrderRepository orderRepository;
    private final OrderLineRepository orderLineRepository;

    public OrderQueryServiceImpl(OrderRepository orderRepository, OrderLineRepository orderLineRepository) {
        this.orderRepository = orderRepository;
        this.orderLineRepository = orderLineRepository;
    }

    @Override
    public Optional<Order> getById(Long orderId) {
        return orderRepository.findById(orderId);
    }

    @Override
    public Page<Order> getByCustomerId(Long customerId, Pageable pageable) {
        return orderRepository.findByCustomerId(customerId, pageable);
    }

    @Override
    public Page<Order> getByStatus(OrderStatus status, Pageable pageable) {
        return orderRepository.findByStatus(status, pageable);
    }

    @Override
    public Page<OrderLine> getLinesByVariant(Long variantId, Pageable pageable) {
        return orderLineRepository.findByVariantId(variantId, pageable);
    }
}

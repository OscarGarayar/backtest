package com.bambinos.central.pricing.application.internal.acl;

import com.bambinos.central.orders.infrastructure.persistence.jpa.OrderRepository;
import com.bambinos.central.pricing.domain.services.CustomerVerificationService;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio de verificación de clientes
 * Utiliza ACL (Anti-Corruption Layer) para consultar Orders bounded context
 */
@Service
public class CustomerVerificationServiceImpl implements CustomerVerificationService {

    private final OrderRepository orderRepository;

    public CustomerVerificationServiceImpl(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public boolean isFirstPurchase(Long customerId) {
        if (customerId == null) {
            return false;
        }

        // Verificar si el cliente tiene órdenes previas
        long orderCount = orderRepository.findByCustomerId(customerId, org.springframework.data.domain.Pageable.unpaged())
                .getTotalElements();

        return orderCount == 0;
    }
}


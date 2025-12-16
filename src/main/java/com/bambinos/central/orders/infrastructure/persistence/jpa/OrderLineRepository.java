package com.bambinos.central.orders.infrastructure.persistence.jpa;

import com.bambinos.central.orders.domain.model.entities.OrderLine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderLineRepository extends JpaRepository<OrderLine, Long> {
    Page<OrderLine> findByVariantId(Long variantId, Pageable pageable);
}

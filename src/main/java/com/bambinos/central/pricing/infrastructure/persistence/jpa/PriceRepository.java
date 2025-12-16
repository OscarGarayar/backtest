package com.bambinos.central.pricing.infrastructure.persistence.jpa;

import com.bambinos.central.pricing.domain.model.aggregates.Price;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PriceRepository extends JpaRepository<Price, Long> {
    Optional<Price> findByVariantId(Long variantId);
    Page<Price> findByActiveTrue(Pageable pageable);
    Page<Price> findByVariantIdIn(Iterable<Long> variantIds, Pageable pageable);
    long countByVariantIdInAndActiveTrue(Iterable<Long> variantIds);
}

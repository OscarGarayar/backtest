package com.bambinos.central.catalog.infrastructure.persistence.jpa;

import com.bambinos.central.catalog.domain.model.entities.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {
    Optional<ProductVariant> findBySku_Value(String value);
}

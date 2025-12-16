package com.bambinos.central.catalog.infrastructure.persistence.jpa;

import com.bambinos.central.catalog.domain.model.entities.ProductCompleteness;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductCompletenessRepository extends JpaRepository<ProductCompleteness, Long> {
}

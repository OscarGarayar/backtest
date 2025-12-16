package com.bambinos.central.catalog.infrastructure.persistence.jpa;

import com.bambinos.central.catalog.domain.model.aggregates.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByVariants_Sku_Value(String value);
    Optional<Product> findByVariants_Id(Long variantsId);
    Page<Product> findAll(Pageable pageable);
}

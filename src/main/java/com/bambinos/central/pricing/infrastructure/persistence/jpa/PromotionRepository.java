package com.bambinos.central.pricing.infrastructure.persistence.jpa;

import com.bambinos.central.pricing.domain.model.entities.Promotion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {
    List<Promotion> findByActiveTrue();
    List<Promotion> findByValidRange_StartDateBeforeAndValidRange_EndDateAfter(LocalDate start, LocalDate end);
    Page<Promotion> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
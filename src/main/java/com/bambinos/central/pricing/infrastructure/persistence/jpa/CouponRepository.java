package com.bambinos.central.pricing.infrastructure.persistence.jpa;

import com.bambinos.central.pricing.domain.model.aggregates.Coupon;
import com.bambinos.central.pricing.domain.model.valueobjects.CouponStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {
    Optional<Coupon> findByCode(String code);
    boolean existsByCode(String code);
    List<Coupon> findByStatus(CouponStatus status);
}

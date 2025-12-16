package com.bambinos.central.pricing.application.internal.queryservice;

import com.bambinos.central.pricing.domain.model.aggregates.Coupon;
import com.bambinos.central.pricing.domain.model.valueobjects.CouponStatus;
import com.bambinos.central.pricing.domain.services.CouponQueryService;
import com.bambinos.central.pricing.infrastructure.persistence.jpa.CouponRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CouponQueryServiceImpl implements CouponQueryService {

    private final CouponRepository couponRepository;

    public CouponQueryServiceImpl(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    @Override
    public Optional<Coupon> findByCode(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        return couponRepository.findByCode(code.toUpperCase().trim());
    }

    @Override
    public Optional<Coupon> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return couponRepository.findById(id);
    }

    @Override
    public List<Coupon> findAllActive() {
        return couponRepository.findByStatus(CouponStatus.ACTIVE);
    }

    @Override
    public List<Coupon> findAll() {
        return couponRepository.findAll();
    }
}

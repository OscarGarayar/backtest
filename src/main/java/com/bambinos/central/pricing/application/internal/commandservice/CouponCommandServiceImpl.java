package com.bambinos.central.pricing.application.internal.commandservice;

import com.bambinos.central.pricing.domain.model.aggregates.Coupon;
import com.bambinos.central.pricing.domain.model.commands.*;
import com.bambinos.central.pricing.domain.model.valueobjects.*;
import com.bambinos.central.pricing.domain.services.CouponCommandService;
import com.bambinos.central.pricing.domain.services.CustomerVerificationService;
import com.bambinos.central.pricing.infrastructure.persistence.jpa.CouponRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Service
@Transactional
public class CouponCommandServiceImpl implements CouponCommandService {

    private final CouponRepository couponRepository;
    private final CustomerVerificationService customerVerificationService;

    public CouponCommandServiceImpl(CouponRepository couponRepository,
                                     CustomerVerificationService customerVerificationService) {
        this.couponRepository = couponRepository;
        this.customerVerificationService = customerVerificationService;
    }

    @Override
    public Coupon handle(CreateCouponCommand command) {
        // Validar que el código no exista
        if (couponRepository.existsByCode(command.code())) {
            throw new IllegalArgumentException("Coupon code already exists: " + command.code());
        }

        // Crear los value objects
        CouponDiscountRule discountRule = new CouponDiscountRule(
            command.discountType(),
            command.discountValue(),
            command.maxDiscountAmount()
        );

        ValidityPeriod validityPeriod = new ValidityPeriod(
            command.startDate(),
            command.endDate()
        );

        UsageRestrictions restrictions = new UsageRestrictions(
            command.maxUsages(),
            command.minPurchaseAmount(),
            command.firstPurchaseOnly()
        );

        // Crear el agregado
        Coupon coupon = new Coupon(
            command.code(),
            command.description(),
            discountRule,
            validityPeriod,
            restrictions
        );

        return couponRepository.save(coupon);
    }

    @Override
    public Optional<Coupon> handle(ActivateCouponCommand command) {
        return couponRepository.findById(command.couponId())
                .map(coupon -> {
                    coupon.activate();
                    return couponRepository.save(coupon);
                });
    }

    @Override
    public Optional<Coupon> handle(DeactivateCouponCommand command) {
        return couponRepository.findById(command.couponId())
                .map(coupon -> {
                    coupon.deactivate();
                    return couponRepository.save(coupon);
                });
    }

    @Override
    public CouponApplicationResult handle(ValidateCouponCommand command) {
        // Buscar el cupón
        Optional<Coupon> couponOpt = couponRepository.findByCode(command.couponCode());

        if (couponOpt.isEmpty()) {
            return CouponApplicationResult.failure(
                command.couponCode(),
                command.purchaseAmount(),
                "Coupon not found"
            );
        }

        Coupon coupon = couponOpt.get();

        // Verificar si es primera compra del cliente
        boolean isFirstPurchase = false;
        if (command.customerId() != null) {
            isFirstPurchase = customerVerificationService.isFirstPurchase(command.customerId());
        }

        // Validar si puede ser aplicado
        if (!coupon.canBeApplied(command.purchaseAmount(), isFirstPurchase, LocalDate.now())) {
            String message = buildValidationMessage(coupon, command.purchaseAmount(), isFirstPurchase);
            return CouponApplicationResult.failure(
                command.couponCode(),
                command.purchaseAmount(),
                message
            );
        }

        // Calcular el descuento (sin aplicarlo)
        BigDecimal discountAmount = coupon.calculateDiscountAmount(command.purchaseAmount());
        BigDecimal finalAmount = coupon.applyDiscount(command.purchaseAmount());

        return CouponApplicationResult.success(
            coupon.getCode(),
            command.purchaseAmount(),
            discountAmount,
            finalAmount,
            coupon.getDiscountRule().getType().name()
        );
    }

    @Override
    @Transactional
    public CouponApplicationResult handle(ApplyCouponCommand command) {
        // Buscar el cupón
        Optional<Coupon> couponOpt = couponRepository.findByCode(command.couponCode());

        if (couponOpt.isEmpty()) {
            return CouponApplicationResult.failure(
                command.couponCode(),
                command.purchaseAmount(),
                "Coupon not found"
            );
        }

        Coupon coupon = couponOpt.get();

        // Verificar si es primera compra del cliente
        boolean isFirstPurchase = false;
        if (command.customerId() != null) {
            isFirstPurchase = customerVerificationService.isFirstPurchase(command.customerId());
        }

        // Validar si puede ser aplicado
        if (!coupon.canBeApplied(command.purchaseAmount(), isFirstPurchase, LocalDate.now())) {
            String message = buildValidationMessage(coupon, command.purchaseAmount(), isFirstPurchase);
            return CouponApplicationResult.failure(
                command.couponCode(),
                command.purchaseAmount(),
                message
            );
        }

        // Calcular el descuento
        BigDecimal discountAmount = coupon.calculateDiscountAmount(command.purchaseAmount());
        BigDecimal finalAmount = coupon.applyDiscount(command.purchaseAmount());

        // Registrar el uso del cupón
        try {
            coupon.use();
            couponRepository.save(coupon);
        } catch (IllegalStateException e) {
            return CouponApplicationResult.failure(
                command.couponCode(),
                command.purchaseAmount(),
                "Error applying coupon: " + e.getMessage()
            );
        }

        return CouponApplicationResult.success(
            coupon.getCode(),
            command.purchaseAmount(),
            discountAmount,
            finalAmount,
            coupon.getDiscountRule().getType().name()
        );
    }

    // Helper method para construir mensajes de validación
    private String buildValidationMessage(Coupon coupon, BigDecimal purchaseAmount, boolean isFirstPurchase) {
        if (coupon.getStatus() != CouponStatus.ACTIVE) {
            return "Coupon is not active. Current status: " + coupon.getStatus();
        }

        if (!coupon.getValidityPeriod().isActiveToday()) {
            return "Coupon is expired or not yet valid";
        }

        if (coupon.isExhausted()) {
            return "Coupon has reached maximum usages";
        }

        if (!coupon.getRestrictions().meetsMinimumPurchase(purchaseAmount)) {
            return "Purchase amount does not meet minimum requirement of " +
                   coupon.getRestrictions().getMinPurchaseAmount();
        }

        if (coupon.getRestrictions().isFirstPurchaseOnly() && !isFirstPurchase) {
            return "Coupon is only valid for first purchase";
        }

        return "Coupon cannot be applied";
    }
}

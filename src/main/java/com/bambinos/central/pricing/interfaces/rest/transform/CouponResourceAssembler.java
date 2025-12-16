package com.bambinos.central.pricing.interfaces.rest.transform;

import com.bambinos.central.pricing.domain.model.aggregates.Coupon;
import com.bambinos.central.pricing.domain.model.commands.*;
import com.bambinos.central.pricing.domain.model.valueobjects.CouponApplicationResult;
import com.bambinos.central.pricing.interfaces.rest.resources.request.ApplyCouponResource;
import com.bambinos.central.pricing.interfaces.rest.resources.request.CreateCouponResource;
import com.bambinos.central.pricing.interfaces.rest.resources.request.ValidateCouponResource;
import com.bambinos.central.pricing.interfaces.rest.resources.response.CouponApplicationResource;
import com.bambinos.central.pricing.interfaces.rest.resources.response.CouponResource;

/**
 * Assembler para transformar entre domain models y REST resources de cupones
 */
public class CouponResourceAssembler {

    /**
     * Convierte un Coupon (aggregate) a CouponResource (DTO)
     */
    public static CouponResource toResource(Coupon coupon) {
        return new CouponResource(
                coupon.getId(),
                coupon.getCode(),
                coupon.getDescription(),
                coupon.getDiscountRule().getType().name(),
                coupon.getDiscountRule().getValue(),
                coupon.getDiscountRule().getMaxDiscountAmount(),
                coupon.getValidityPeriod().getStartDate(),
                coupon.getValidityPeriod().getEndDate(),
                coupon.getStatus().name(),
                coupon.getRestrictions().getMaxUsages(),
                coupon.getCurrentUsages(),
                coupon.getRemainingUsages(),
                coupon.getRestrictions().getMinPurchaseAmount(),
                coupon.getRestrictions().getFirstPurchaseOnly()
        );
    }

    /**
     * Convierte CreateCouponResource a CreateCouponCommand
     */
    public static CreateCouponCommand toCommand(CreateCouponResource resource) {
        return new CreateCouponCommand(
                resource.code(),
                resource.description(),
                resource.discountType(),
                resource.discountValue(),
                resource.maxDiscountAmount(),
                resource.startDate(),
                resource.endDate(),
                resource.maxUsages(),
                resource.minPurchaseAmount(),
                resource.firstPurchaseOnly()
        );
    }

    /**
     * Convierte ValidateCouponResource a ValidateCouponCommand
     */
    public static ValidateCouponCommand toCommand(ValidateCouponResource resource) {
        return new ValidateCouponCommand(
                resource.couponCode(),
                resource.purchaseAmount(),
                resource.customerId()
        );
    }

    /**
     * Convierte ApplyCouponResource a ApplyCouponCommand
     */
    public static ApplyCouponCommand toCommand(ApplyCouponResource resource) {
        return new ApplyCouponCommand(
                resource.couponCode(),
                resource.purchaseAmount(),
                resource.customerId()
        );
    }

    /**
     * Convierte CouponApplicationResult (domain) a CouponApplicationResource (DTO)
     */
    public static CouponApplicationResource toResource(CouponApplicationResult result) {
        return new CouponApplicationResource(
                result.couponCode(),
                result.originalAmount(),
                result.discountAmount(),
                result.finalAmount(),
                result.discountType(),
                result.applied(),
                result.message()
        );
    }
}


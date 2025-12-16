package com.bambinos.central.pricing.interfaces.rest;

import com.bambinos.central.pricing.domain.model.commands.ActivateCouponCommand;
import com.bambinos.central.pricing.domain.model.commands.DeactivateCouponCommand;
import com.bambinos.central.pricing.domain.services.CouponCommandService;
import com.bambinos.central.pricing.domain.services.CouponQueryService;
import com.bambinos.central.pricing.interfaces.rest.resources.request.ApplyCouponResource;
import com.bambinos.central.pricing.interfaces.rest.resources.request.CreateCouponResource;
import com.bambinos.central.pricing.interfaces.rest.resources.request.ValidateCouponResource;
import com.bambinos.central.pricing.interfaces.rest.resources.response.CouponApplicationResource;
import com.bambinos.central.pricing.interfaces.rest.resources.response.CouponResource;
import com.bambinos.central.pricing.interfaces.rest.transform.CouponResourceAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/v1/coupons")
@Tag(name = "Coupons", description = "Coupon management endpoints")
public class CouponController {

    private final CouponCommandService couponCommandService;
    private final CouponQueryService couponQueryService;

    public CouponController(CouponCommandService couponCommandService,
                           CouponQueryService couponQueryService) {
        this.couponCommandService = couponCommandService;
        this.couponQueryService = couponQueryService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Get all coupons", description = "Returns a list of all coupons")
    public ResponseEntity<List<CouponResource>> getAllCoupons() {
        var coupons = couponQueryService.findAll()
                .stream()
                .map(CouponResourceAssembler::toResource)
                .toList();
        return ResponseEntity.ok(coupons);
    }

    @GetMapping("/active")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Get active coupons", description = "Returns only active coupons")
    public ResponseEntity<List<CouponResource>> getActiveCoupons() {
        var coupons = couponQueryService.findAllActive()
                .stream()
                .map(CouponResourceAssembler::toResource)
                .toList();
        return ResponseEntity.ok(coupons);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Get coupon by ID", description = "Returns a coupon by its ID")
    public ResponseEntity<CouponResource> getCouponById(@PathVariable Long id) {
        return couponQueryService.findById(id)
                .map(CouponResourceAssembler::toResource)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/code/{code}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Get coupon by code", description = "Returns a coupon by its code")
    public ResponseEntity<CouponResource> getCouponByCode(@PathVariable String code) {
        return couponQueryService.findByCode(code)
                .map(CouponResourceAssembler::toResource)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Create coupon", description = "Creates a new coupon")
    public ResponseEntity<CouponResource> createCoupon(@RequestBody CreateCouponResource resource) {
        try {
            var command = CouponResourceAssembler.toCommand(resource);
            var coupon = couponCommandService.handle(command);
            var response = CouponResourceAssembler.toResource(coupon);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Activate coupon", description = "Activates a coupon making it available for use")
    public ResponseEntity<CouponResource> activateCoupon(@PathVariable Long id) {
        var command = new ActivateCouponCommand(id);
        return couponCommandService.handle(command)
                .map(CouponResourceAssembler::toResource)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Deactivate coupon", description = "Deactivates a coupon preventing its use")
    public ResponseEntity<CouponResource> deactivateCoupon(@PathVariable Long id) {
        var command = new DeactivateCouponCommand(id);
        return couponCommandService.handle(command)
                .map(CouponResourceAssembler::toResource)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/validate")
    @Operation(summary = "Validate coupon",
               description = "Validates a coupon without registering its use. Returns discount preview.")
    public ResponseEntity<CouponApplicationResource> validateCoupon(@RequestBody ValidateCouponResource resource) {
        var command = CouponResourceAssembler.toCommand(resource);
        var result = couponCommandService.handle(command);
        var response = CouponResourceAssembler.toResource(result);

        if (response.applied()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
        }
    }

    @PostMapping("/apply")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Apply coupon",
               description = "Applies a coupon and registers its use. Returns final amount with discount.")
    public ResponseEntity<CouponApplicationResource> applyCoupon(@RequestBody ApplyCouponResource resource) {
        var command = CouponResourceAssembler.toCommand(resource);
        var result = couponCommandService.handle(command);
        var response = CouponResourceAssembler.toResource(result);

        if (response.applied()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
        }
    }
}

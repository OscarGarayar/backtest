package com.bambinos.central.pricing.interfaces.rest;

import com.bambinos.central.pricing.domain.model.aggregates.Price;
import com.bambinos.central.pricing.domain.services.PricingCommandService;
import com.bambinos.central.pricing.domain.services.PricingQueryService;
import com.bambinos.central.pricing.interfaces.rest.resources.request.CreatePriceResource;
import com.bambinos.central.pricing.interfaces.rest.resources.request.UpdatePriceResource;
import com.bambinos.central.pricing.interfaces.rest.resources.response.PriceResource;
import com.bambinos.central.pricing.interfaces.rest.transform.PricingResourceAssembler;
import com.bambinos.central.shared.interfaces.rest.resources.PagedResource;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1/pricing/prices")
public class PricingController {
    private final PricingCommandService pricingCommandService;
    private final PricingQueryService pricingQueryService;

    public PricingController(PricingCommandService pricingCommandService, PricingQueryService pricingQueryService) {
        this.pricingCommandService = pricingCommandService;
        this.pricingQueryService = pricingQueryService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<PriceResource> createPrice(@Valid @RequestBody CreatePriceResource resource){
        var price = pricingCommandService.createBasePrice(resource.variantId(), resource.basePrice());
        return ResponseEntity.ok(PricingResourceAssembler.toResource(price));
    }

    @PutMapping("/{variantId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<PriceResource> updatePrice(
            @PathVariable Long variantId,
            @Valid @RequestBody UpdatePriceResource resource){
        var price = pricingCommandService.updatePrice(variantId, resource.newPrice());
        return ResponseEntity.ok(PricingResourceAssembler.toResource(price));
    }

    @GetMapping("/{variantId}")
    public ResponseEntity<PriceResource> getPrice(@PathVariable Long variantId) {
        Optional<Price> price = pricingQueryService.getPriceByVariant(variantId);
        return price.map(value -> ResponseEntity.ok(PricingResourceAssembler.toResource(value)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<PagedResource<PriceResource>> getAllActivePrices(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy){
        Page<PriceResource> pageResult = pricingQueryService.getAllActivePrices(page, size, sortBy)
                .map(PricingResourceAssembler::toResource);

        PagedResource<PriceResource> response = new PagedResource<>(
                pageResult.getContent(),
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                pageResult.isFirst(),
                pageResult.isLast()
        );

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{variantId}/activate")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<PriceResource> activatePrice(@PathVariable Long variantId) {
        try {
            pricingCommandService.activatePrice(variantId);
            var price = pricingQueryService.getPriceByVariant(variantId)
                    .orElseThrow(() -> new IllegalArgumentException("Price not found"));
            return ResponseEntity.ok(PricingResourceAssembler.toResource(price));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PatchMapping("/{variantId}/deactivate")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<PriceResource> deactivatePrice(@PathVariable Long variantId) {
        pricingCommandService.deactivatePrice(variantId);
        var price = pricingQueryService.getPriceByVariant(variantId)
                .orElseThrow(() -> new IllegalArgumentException("Price not found"));
        return ResponseEntity.ok(PricingResourceAssembler.toResource(price));
    }
}

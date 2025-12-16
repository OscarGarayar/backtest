//package com.bambinos.central.pricing.interfaces.rest;
//
//import com.bambinos.central.pricing.domain.services.PricingQueryService;
//import com.bambinos.central.pricing.interfaces.rest.resources.request.PromotionResource;
//import com.bambinos.central.pricing.interfaces.rest.transform.PricingResourceAssembler;
//import com.bambinos.central.shared.interfaces.rest.resources.PagedResource;
//import org.springframework.data.domain.Page;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//
//@RestController
//@RequestMapping("/api/v1/pricing/promotions")
//public class PromotionController {
//    private final PricingQueryService pricingQueryService;
//
//    public PromotionController(PricingQueryService pricingQueryService) {
//        this.pricingQueryService = pricingQueryService;
//    }
//
//    @GetMapping
//    public ResponseEntity<PagedResource<PromotionResource>> getActivePromotions(
//            @RequestParam(defaultValue = "0") int page,
//            @RequestParam(defaultValue = "10") int size,
//            @RequestParam(defaultValue = "id") String sortBy){
//        Page<PromotionResource> pageResult = pricingQueryService.getActivePromotions(page, size, sortBy)
//                .map(PricingResourceAssembler::toResource);
//
//        PagedResource<PromotionResource> response = new PagedResource<>(
//                pageResult.getContent(),
//                pageResult.getNumber(),
//                pageResult.getSize(),
//                pageResult.getTotalElements(),
//                pageResult.getTotalPages(),
//                pageResult.isFirst(),
//                pageResult.isLast()
//        );
//
//        return ResponseEntity.ok(response);
//    }
//}

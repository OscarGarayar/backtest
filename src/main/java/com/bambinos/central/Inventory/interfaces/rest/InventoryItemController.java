package com.bambinos.central.Inventory.interfaces.rest;

import com.bambinos.central.Inventory.domain.service.InventoryCommandService;
import com.bambinos.central.Inventory.domain.service.InventoryQueryService;
import com.bambinos.central.Inventory.interfaces.rest.resources.request.AdjustStockResource;
import com.bambinos.central.Inventory.interfaces.rest.resources.request.ReserveStockResource;
import com.bambinos.central.Inventory.interfaces.rest.resources.response.InventoryItemResource;
import com.bambinos.central.Inventory.interfaces.rest.transform.InventoryItemResourceFromEntityAssembler;
import com.bambinos.central.shared.interfaces.rest.resources.PagedResource;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventory/items")
public class InventoryItemController {
    private final InventoryCommandService inventoryCommandService;
    private final InventoryQueryService inventoryQueryService;

    public InventoryItemController(InventoryCommandService inventoryCommandService, InventoryQueryService inventoryQueryService) {
        this.inventoryCommandService = inventoryCommandService;
        this.inventoryQueryService = inventoryQueryService;
    }
    @PostMapping("/{variantId}/increase")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> increaseStock(@PathVariable Long variantId,
                                              @Valid @RequestBody AdjustStockResource resource){
        inventoryCommandService.increaseStock(variantId, resource.quantity());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{variantId}/decrease")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> decreaseStock(@PathVariable Long variantId,
                                              @Valid @RequestBody AdjustStockResource resource){
        inventoryCommandService.decreaseStock(variantId, resource.quantity());
        return ResponseEntity.noContent().build();
    }
//    No borrar
//    @PostMapping("/{variantId}/reserve")
//    @PreAuthorize("hasRole('ROLE_ADMIN')")
//    public ResponseEntity<Void> reserveStock(@PathVariable Long variantId,
//                                             @Valid @RequestBody AdjustStockResource resource){
//        inventoryCommandService.reserveStock(variantId, resource.quantity());
//        return ResponseEntity.noContent().build();
//    }

//    @PostMapping("/{variantId}/release")
//    @PreAuthorize("hasRole('ROLE_ADMIN')")
//    public ResponseEntity<Void> releaseStock(@PathVariable Long variantId,
//                                             @Valid @RequestBody AdjustStockResource resource){
//        inventoryCommandService.releaseStock(variantId, resource.quantity());
//        return ResponseEntity.noContent().build();
//    }

//    @PostMapping("/{variantId}/commit")
//    @PreAuthorize("hasRole('ROLE_ADMIN')")
//    public ResponseEntity<Void> commitReservation(@PathVariable Long variantId,
//                                                  @Valid @RequestBody ReserveStockResource resource){
//        inventoryCommandService.commitReservation(variantId, resource.quantity());
//        return ResponseEntity.noContent().build();
//    }

    @GetMapping("/{variantId}")
    public ResponseEntity<InventoryItemResource> getByVariant(@PathVariable Long variantId){
        return inventoryQueryService.getByVariantId(variantId)
                .map(InventoryItemResourceFromEntityAssembler::toResource)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<PagedResource<InventoryItemResource>> getAllInventory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy
    ){
        Page<InventoryItemResource> pageResult = inventoryQueryService.getAllInventory(page, size, sortBy)
                .map(InventoryItemResourceFromEntityAssembler::toResource);

        PagedResource<InventoryItemResource> response = new PagedResource<>(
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

}

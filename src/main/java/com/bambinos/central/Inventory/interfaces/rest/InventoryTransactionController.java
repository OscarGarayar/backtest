package com.bambinos.central.Inventory.interfaces.rest;

import com.bambinos.central.Inventory.domain.service.InventoryQueryService;
import com.bambinos.central.Inventory.interfaces.rest.resources.response.InventoryTransactionResource;
import com.bambinos.central.Inventory.interfaces.rest.transform.InventoryTransactionResourceFromEntityAssembler;
import com.bambinos.central.shared.interfaces.rest.resources.PagedResource;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/inventory/transactions")
public class InventoryTransactionController {
    private final InventoryQueryService inventoryQueryService;

    public InventoryTransactionController(InventoryQueryService inventoryQueryService) {
        this.inventoryQueryService = inventoryQueryService;
    }

    @GetMapping("/item/{inventoryItemId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<PagedResource<InventoryTransactionResource>> getTransactionByItem(
            @PathVariable Long inventoryItemId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy){
        Page<InventoryTransactionResource> pageResult = inventoryQueryService.getTransactionByInventoryItem(inventoryItemId, page, size, sortBy)
                .map(InventoryTransactionResourceFromEntityAssembler::toResource);

        PagedResource<InventoryTransactionResource> response = new PagedResource<>(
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

    @GetMapping("/type/{type}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<PagedResource<InventoryTransactionResource>> getTransactionByType(
            @PathVariable String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy){
        Page<InventoryTransactionResource> pageResult = inventoryQueryService.getTransactionByType(type, page, size, sortBy)
                .map(InventoryTransactionResourceFromEntityAssembler::toResource);

        PagedResource<InventoryTransactionResource> response = new PagedResource<>(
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

package com.bambinos.central.store.interfaces.rest;

import com.bambinos.central.store.domain.model.aggregates.Store;
import com.bambinos.central.store.domain.model.commands.ActivateStoreCommand;
import com.bambinos.central.store.domain.model.commands.DeactivateStoreCommand;
import com.bambinos.central.store.domain.services.StoreCommandService;
import com.bambinos.central.store.domain.services.StoreQueryService;
import com.bambinos.central.store.interfaces.rest.resources.request.CreateStoreResource;
import com.bambinos.central.store.interfaces.rest.resources.request.UpdateStoreResource;
import com.bambinos.central.store.interfaces.rest.resources.response.StoreResource;
import com.bambinos.central.store.interfaces.rest.transform.CreateStoreCommandFromResourceAssembler;
import com.bambinos.central.store.interfaces.rest.transform.StoreResourceFromEntityAssembler;
import com.bambinos.central.store.interfaces.rest.transform.UpdateStoreCommandFromResourceAssembler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/stores")
@Tag(name = "Store", description = "Store Management API")
public class StoreController {

    private final StoreCommandService storeCommandService;
    private final StoreQueryService storeQueryService;

    public StoreController(StoreCommandService storeCommandService, 
                          StoreQueryService storeQueryService) {
        this.storeCommandService = storeCommandService;
        this.storeQueryService = storeQueryService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Create a new store", description = "Creates a new store (max 3 stores allowed)")
    public ResponseEntity<StoreResource> createStore(@Valid @RequestBody CreateStoreResource resource) {
        try {
            var command = CreateStoreCommandFromResourceAssembler.toCommandFromResource(resource);
            var store = storeCommandService.createStore(command);
            var storeResource = StoreResourceFromEntityAssembler.toResourceFromEntity(store);
            return new ResponseEntity<>(storeResource, HttpStatus.CREATED);
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{storeId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Update store information", description = "Updates an existing store's information")
    public ResponseEntity<StoreResource> updateStore(
            @PathVariable Long storeId,
            @Valid @RequestBody UpdateStoreResource resource) {
        try {
            var command = UpdateStoreCommandFromResourceAssembler.toCommandFromResource(storeId, resource);
            var store = storeCommandService.updateStore(command);
            return store.map(StoreResourceFromEntityAssembler::toResourceFromEntity)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PatchMapping("/{storeId}/activate")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Activate a store", description = "Activates an inactive store")
    public ResponseEntity<StoreResource> activateStore(@PathVariable Long storeId) {
        try {
            var command = new ActivateStoreCommand(storeId);
            var store = storeCommandService.activateStore(command);
            return store.map(StoreResourceFromEntityAssembler::toResourceFromEntity)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PatchMapping("/{storeId}/deactivate")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Deactivate a store", description = "Deactivates an active store (at least one must remain active)")
    public ResponseEntity<StoreResource> deactivateStore(@PathVariable Long storeId) {
        try {
            var command = new DeactivateStoreCommand(storeId);
            var store = storeCommandService.deactivateStore(command);
            return store.map(StoreResourceFromEntityAssembler::toResourceFromEntity)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{storeId}")
    @Operation(summary = "Get store by ID", description = "Retrieves a store by its ID")
    public ResponseEntity<StoreResource> getStoreById(@PathVariable Long storeId) {
        return storeQueryService.getStoreById(storeId)
                .map(StoreResourceFromEntityAssembler::toResourceFromEntity)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/all")
    @Operation(summary = "Get all stores", description = "Retrieves all stores")
    public ResponseEntity<List<StoreResource>> getAllStores() {
        List<Store> stores = storeQueryService.getAllStores();
        List<StoreResource> resources = stores.stream()
                .map(StoreResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        return ResponseEntity.ok(resources);
    }

    @GetMapping("/active")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Get active stores", description = "Retrieves all active stores")
    public ResponseEntity<List<StoreResource>> getActiveStores() {
        List<Store> stores = storeQueryService.getActiveStores();
        List<StoreResource> resources = stores.stream()
                .map(StoreResourceFromEntityAssembler::toResourceFromEntity)
                .toList();
        return ResponseEntity.ok(resources);
    }

    @GetMapping("/count/active")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Count active stores", description = "Returns the count of active stores")
    public ResponseEntity<Long> countActiveStores() {
        long count = storeQueryService.countActiveStores();
        return ResponseEntity.ok(count);
    }
}


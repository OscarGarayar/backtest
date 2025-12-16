package com.bambinos.central.catalog.interfaces.rest;

import com.bambinos.central.catalog.domain.model.aggregates.Product;
import com.bambinos.central.catalog.domain.model.entities.ProductImage;
import com.bambinos.central.catalog.domain.model.entities.ProductVariant;
import com.bambinos.central.catalog.domain.services.CatalogCommandService;
import com.bambinos.central.catalog.domain.services.CatalogQueryService;
import com.bambinos.central.catalog.interfaces.rest.resources.request.AddImageResource;
import com.bambinos.central.catalog.interfaces.rest.resources.request.AddVariantResource;
import com.bambinos.central.catalog.interfaces.rest.resources.request.ProductRequestResource;
import com.bambinos.central.catalog.interfaces.rest.resources.response.ProductImageResource;
import com.bambinos.central.catalog.interfaces.rest.resources.response.ProductResource;
import com.bambinos.central.catalog.interfaces.rest.resources.response.ProductVariantResource;
import com.bambinos.central.catalog.interfaces.rest.transform.ProductResourceFromEntityAssembler;
import com.bambinos.central.shared.interfaces.rest.resources.PagedResource;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/catalog/products")
public class ProductController {
    private final CatalogCommandService catalogCommandService;
    private final CatalogQueryService catalogQueryService;

    public ProductController(CatalogCommandService catalogCommandService, CatalogQueryService catalogQueryService) {
        this.catalogCommandService = catalogCommandService;
        this.catalogQueryService = catalogQueryService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<ProductResource> createProduct(
            @Valid @RequestBody ProductRequestResource resource) {
        Product product = catalogCommandService.createProduct(resource.name(), resource.description(), resource.categoryId());
        return ResponseEntity.ok(ProductResourceFromEntityAssembler.toResource(product));
    }

    @PatchMapping("/{id}/discontinue")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> discontinueProduct(@PathVariable Long id){
        catalogCommandService.discontinueProduct(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<ProductResource> publishProduct(@PathVariable Long id) {
        catalogCommandService.publishProduct(id);
        Product product = catalogQueryService.getProductById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return ResponseEntity.ok(ProductResourceFromEntityAssembler.toResource(product));
    }

    @PatchMapping("/{id}/unpublish")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<ProductResource> unpublishProduct(@PathVariable Long id) {
        catalogCommandService.unpublishProduct(id);
        Product product = catalogQueryService.getProductById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return ResponseEntity.ok(ProductResourceFromEntityAssembler.toResource(product));
    }

    @PostMapping("/{id}/variants")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<ProductVariantResource> addVariant(@PathVariable Long id,
                                                             @Valid @RequestBody AddVariantResource resource) {
        ProductVariant variant = catalogCommandService.addVariant(id, resource.sku(), resource.attributes(), resource.price());
        return ResponseEntity.ok(ProductResourceFromEntityAssembler.toVariantResource(variant));
    }

    @DeleteMapping("/{id}/variants/{variantId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> removeVariant(@PathVariable Long id, @PathVariable Long variantId) {
        catalogCommandService.removeVariant(id, variantId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResource> getProduct(@PathVariable Long id) {
        return catalogQueryService.getProductById(id)
                .map(ProductResourceFromEntityAssembler::toResource)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/page")
    public ResponseEntity<PagedResource<ProductResource>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy
    ) {
        Page<ProductResource> pageResult = catalogQueryService.getAllProducts(page, size, sortBy)
                .map(ProductResourceFromEntityAssembler::toResource);

        PagedResource<ProductResource> response = new PagedResource<>(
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

    @PostMapping("/{id}/images")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<ProductImageResource> addImageToProduct(
            @PathVariable Long id,
            @Valid @RequestBody AddImageResource resource) {

        catalogCommandService.addImageToProduct(id, resource.url(), resource.type(), resource.position());

        Product product = catalogQueryService.getProductById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        ProductImage image = product.getImages().getLast();

        return ResponseEntity.ok(new ProductImageResource(
                image.getId(),
                image.getUrl(),
                image.getType().name(),
                image.getPosition()
        ));
    }

    @PostMapping("/{id}/variants/{variantId}/images")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<ProductImageResource> addImageToVariant(
            @PathVariable Long id,
            @PathVariable Long variantId,
            @Valid @RequestBody AddImageResource resource) {

        catalogCommandService.addImageToVariant(id, variantId, resource.url(), resource.type(), resource.position());

        Product product = catalogQueryService.getProductById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        ProductVariant variant = product.getVariants().stream()
                .filter(v -> v.getId().equals(variantId))
                .findFirst()
                .orElseThrow();

        ProductImage image = variant.getImages().getLast();

        return ResponseEntity.ok(new ProductImageResource(
                image.getId(),
                image.getUrl(),
                image.getType().name(),
                image.getPosition()
        ));
    }

    @DeleteMapping("/{id}/images/{imageId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> removeImageFromProduct(
            @PathVariable Long id,
            @PathVariable Long imageId) {
        catalogCommandService.removeImageFromProduct(id, imageId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/variants/{variantId}/images/{imageId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> removeImageFromVariant(
            @PathVariable Long id,
            @PathVariable Long variantId,
            @PathVariable Long imageId) {
        catalogCommandService.removeImageFromVariant(id, variantId, imageId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/variants/{variantId}/images/{imageId}/primary")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> changePrimaryImageVariant(
            @PathVariable Long id,
            @PathVariable Long variantId,
            @PathVariable Long imageId) {

        catalogCommandService.changePrimaryImage(id, variantId, imageId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/images/{imageId}/primary")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<Void> changePrimaryImageProduct(
            @PathVariable Long id,
            @PathVariable Long imageId) {

        catalogCommandService.changePrimaryImage(id, null, imageId);
        return ResponseEntity.noContent().build();
    }



}

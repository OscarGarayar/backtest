package com.bambinos.central.catalog.interfaces.rest;

import com.bambinos.central.catalog.domain.model.entities.Category;
import com.bambinos.central.catalog.domain.services.CatalogCommandService;
import com.bambinos.central.catalog.domain.services.CatalogQueryService;
import com.bambinos.central.catalog.interfaces.rest.resources.request.CreateCategoryResource;
import com.bambinos.central.catalog.interfaces.rest.resources.response.CategoryResource;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/catalog/categories")
public class CategoryController {
    private final CatalogQueryService catalogQueryService;
    private final CatalogCommandService catalogCommandService;

    public CategoryController(CatalogQueryService catalogQueryService, CatalogCommandService catalogCommandService) {
        this.catalogQueryService = catalogQueryService;
        this.catalogCommandService = catalogCommandService;
    }

    @GetMapping
    public ResponseEntity<List<CategoryResource>> getAllCategories() {
        List<CategoryResource> resources = catalogQueryService.getAllCategories().stream()
                .map(c -> new CategoryResource(c.getId(), c.getName(),
                        c.getParent() != null ? c.getParent().getId() : null))
                .toList();
        return ResponseEntity.ok(resources);
    }

    @GetMapping("/{parentId}/subcategories")
    public ResponseEntity<List<CategoryResource>> getSubcategories(
            @PathVariable Long parentId){
        List<CategoryResource> resources = catalogQueryService.getSubcategories(parentId).stream()
                .map(c -> new CategoryResource(c.getId(), c.getName(),
                        c.getParent() != null ? c.getParent().getId() : null))
                .toList();
        return ResponseEntity.ok(resources);
    }

    @PostMapping
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<CategoryResource> createCategory(@Valid @RequestBody CreateCategoryResource resource) {
        Category category = catalogCommandService.createCategory(resource.name(), resource.parentId());
        CategoryResource response = new CategoryResource(
                category.getId(),
                category.getName(),
                category.getParent() != null ? category.getParent().getId() : null
        );
        return ResponseEntity.ok(response);
    }


}

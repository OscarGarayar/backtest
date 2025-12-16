package com.bambinos.central.catalog.domain.model.aggregates;

import com.bambinos.central.catalog.domain.model.entities.Category;
import com.bambinos.central.catalog.domain.model.entities.ProductImage;
import com.bambinos.central.catalog.domain.model.entities.ProductVariant;
import com.bambinos.central.catalog.domain.model.valueobjects.ImageType;
import com.bambinos.central.catalog.domain.model.valueobjects.ProductStatus;
import com.bambinos.central.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Entity
public class Product extends AuditableAbstractAggregateRoot<Product> {
    private String name;
    private String description;

    @Enumerated(EnumType.STRING)
    private ProductStatus status;

    @ManyToOne
    private Category category;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "product_id")
    private List<ProductImage> images = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "product_id")
    private List<ProductVariant> variants = new ArrayList<>();

    protected Product(){}

    public Product(String name, String description, Category category){
        if(name == null || name.isBlank()) throw new IllegalArgumentException("Name is null or empty");
        this.name = name;
        this.description = description;
        this.category = category;
        this.status = ProductStatus.DRAFT;
    }

    public void markAsPublished(boolean hasValidStock, boolean hasPrice) {
        if (!hasVariants()) throw new IllegalStateException("Product must have at least one variant");
        if (!hasPrimaryImage()) throw new IllegalStateException("Product must have a primary image");
        if (!hasValidStock) throw new IllegalStateException("Product must have stock > 0");
        if (!hasPrice) throw new IllegalStateException("Product must have a valid price");
        this.status = ProductStatus.PUBLISHED;
    }

    public void markAsReady(){
        this.status = ProductStatus.READY;
    }

    public void markAsDraft(){
        this.status = ProductStatus.DRAFT;
    }

    public void unpublish(){
        if(this.status != ProductStatus.PUBLISHED) {
            throw new IllegalStateException("Only published products can be unpublished");
        }
        this.status = ProductStatus.READY;
    }

    public void discontinue(){
        this.status = ProductStatus.DISCONTINUED;
    }

    public void addImage(ProductImage image){
        if(image.isPrimary() && images.stream().anyMatch(ProductImage::isPrimary)){
            throw new IllegalArgumentException("Product already has PRIMARY image");
        }
        images.add(image);
    }

    public void changePrimaryImage(long imageId){
        ProductImage selected = images.stream()
                .filter(img -> img.getId().equals(imageId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Image not found"));

        images.forEach(img -> img.setType(ImageType.GALLERY));
        selected.setType(ImageType.PRIMARY);
    }

    public void addVariant(ProductVariant variant){
        if(variants.stream().anyMatch(v -> v.getSku().equals(variant.getSku()))){
            throw new IllegalArgumentException("SKU already exists: " + variant.getSku().getValue());
        }
        variants.add(variant);
    }

    public void removeVariant(Long variantId){
        variants.removeIf(v -> v.getId().equals(variantId));
    }

    public void update(String name, String description, Category category) {
        if(name == null || name.isBlank()) throw new IllegalArgumentException("Name is null or empty");
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public boolean hasVariants() {
        return variants != null && !variants.isEmpty();
    }

    public boolean hasPrimaryImage() {
        return images != null && images.stream().anyMatch(ProductImage::isPrimary);
    }


}
package com.bambinos.central.catalog.domain.model.entities;

import com.bambinos.central.catalog.domain.model.valueobjects.Attribute;
import com.bambinos.central.catalog.domain.model.valueobjects.ImageType;
import com.bambinos.central.catalog.domain.model.valueobjects.ProductStatus;
import com.bambinos.central.catalog.domain.model.valueobjects.Sku;
import com.bambinos.central.shared.domain.model.entities.AuditableModel;
import jakarta.persistence.*;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Entity
public class ProductVariant extends AuditableModel {
    @Embedded
    private Sku sku;

    @ElementCollection
    private List<Attribute> attributes = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private ProductStatus status;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "variant_id")
    private List<ProductImage> images = new ArrayList<>();

    protected ProductVariant() {}

    public ProductVariant(Sku sku, List<Attribute> attributes){
        if(sku == null) throw new IllegalArgumentException("SKU is required");
        this.sku = sku;
        this.attributes = attributes != null ? attributes : new ArrayList<>();
        this.status = ProductStatus.DRAFT;
    }

    public void discontinue() {
        this.status = ProductStatus.DISCONTINUED;
    }

    public void addImage(ProductImage image) {
        if(image.isPrimary() && images.stream().anyMatch(ProductImage::isPrimary)){
            throw new IllegalArgumentException("Variant already has a primary image");
        }
        images.add(image);
    }

    public void addOrUpdateImage(ProductImage newImage) {
        if (newImage.isPrimary()) {
            images.forEach(img -> {
                if (img.isPrimary()) {
                    img.setType(ImageType.GALLERY);
                }
            });
        }
        images.add(newImage);
    }

    public void changePrimaryImage(Long imageId) {
        ProductImage selected = images.stream()
                .filter(img -> img.getId().equals(imageId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Image not found"));

        images.forEach(img -> img.setType(ImageType.GALLERY));

        selected.setType(ImageType.PRIMARY);
    }


}

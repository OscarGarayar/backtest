package com.bambinos.central.catalog.domain.model.entities;

import com.bambinos.central.catalog.domain.model.valueobjects.ImageType;
import com.bambinos.central.shared.domain.model.entities.AuditableModel;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;
import lombok.Setter;

@Getter
@Entity
public class ProductImage extends AuditableModel {

    private String url;

    @Setter
    @Enumerated(EnumType.STRING)
    private ImageType type;

    private int position;

    protected ProductImage(){}

    public ProductImage(String url, ImageType type, int position){
        if(url == null || url.isBlank()) throw new IllegalArgumentException("url is null or empty");
        this.url = url;
        this.type = type;
        this.position = position;
    }

    public boolean isPrimary() {
        return this.type == ImageType.PRIMARY;
    }

}

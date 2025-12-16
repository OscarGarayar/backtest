package com.bambinos.central.catalog.interfaces.rest.transform;

import com.bambinos.central.catalog.domain.model.aggregates.Product;
import com.bambinos.central.catalog.domain.model.entities.ProductImage;
import com.bambinos.central.catalog.domain.model.entities.ProductVariant;
import com.bambinos.central.catalog.domain.model.valueobjects.Attribute;
import com.bambinos.central.catalog.interfaces.rest.resources.response.ProductImageResource;
import com.bambinos.central.catalog.interfaces.rest.resources.response.ProductResource;
import com.bambinos.central.catalog.interfaces.rest.resources.response.ProductVariantResource;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ProductResourceFromEntityAssembler {
    public static ProductResource toResource(Product product) {
        List<ProductVariantResource> variants = product.getVariants().stream()
                .map(ProductResourceFromEntityAssembler::toVariantResource)
                .toList();

        List<ProductImageResource> images = product.getImages().stream()
                .map(ProductResourceFromEntityAssembler::toImageResource)
                .toList();

        return new ProductResource(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getStatus().name(),
                product.getCategory() != null ? product.getCategory().getName() : null,
                variants,
                images
        );
    }

    public static ProductVariantResource toVariantResource(ProductVariant variant) {
        Map<String, String> attributes = variant.getAttributes().stream()
                .collect(Collectors.toMap(Attribute::getKeyAttr, Attribute::getValueAttr));

        List<ProductImageResource> images = variant.getImages().stream()
                .map(ProductResourceFromEntityAssembler::toImageResource)
                .toList();

        return new ProductVariantResource(
                variant.getId(),
                variant.getSku().getValue(),
                attributes,
                variant.getStatus().name(),
                images
        );
    }

    public static ProductImageResource toImageResource(ProductImage image) {
        return new ProductImageResource(
                image.getId(),
                image.getUrl(),
                image.getType().name(),
                image.getPosition()
        );
    }
}

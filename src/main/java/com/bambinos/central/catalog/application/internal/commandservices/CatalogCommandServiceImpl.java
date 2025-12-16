package com.bambinos.central.catalog.application.internal.commandservices;

import com.bambinos.central.catalog.domain.model.aggregates.Product;
import com.bambinos.central.catalog.domain.model.entities.Category;
import com.bambinos.central.catalog.domain.model.entities.ProductImage;
import com.bambinos.central.catalog.domain.model.entities.ProductVariant;
import com.bambinos.central.catalog.domain.model.valueobjects.Attribute;
import com.bambinos.central.catalog.domain.model.valueobjects.ImageType;
import com.bambinos.central.catalog.domain.model.valueobjects.ProductStatus;
import com.bambinos.central.catalog.domain.model.valueobjects.Sku;
import com.bambinos.central.catalog.domain.services.CatalogCommandService;
import com.bambinos.central.catalog.infrastructure.persistence.jpa.CategoryRepository;
import com.bambinos.central.catalog.infrastructure.persistence.jpa.ProductCompletenessRepository;
import com.bambinos.central.catalog.infrastructure.persistence.jpa.ProductRepository;
import com.bambinos.central.shared.domain.model.events.PrimaryImageChangedEvent;
import com.bambinos.central.shared.domain.model.events.PrimaryImageRemovedEvent;
import com.bambinos.central.shared.domain.model.events.ProductCreatedEvent;
import com.bambinos.central.shared.domain.model.events.VariantAvailableForSaleEvent;
import com.bambinos.central.shared.domain.model.events.VariantCreatedEvent;
import com.bambinos.central.shared.domain.model.events.VariantRemovedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
public class CatalogCommandServiceImpl implements CatalogCommandService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductCompletenessRepository productCompletenessRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    public CatalogCommandServiceImpl(ProductRepository productRepository, CategoryRepository categoryRepository, ProductCompletenessRepository productCompletenessRepository, ApplicationEventPublisher applicationEventPublisher) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.productCompletenessRepository = productCompletenessRepository;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    public Product createProduct(String name, String description, Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        Product product = new Product(name, description, category);
        Product savedProduct = productRepository.save(product);

        // Publicar evento para crear ProductCompleteness
        applicationEventPublisher.publishEvent(new ProductCreatedEvent(savedProduct.getId()));

        return savedProduct;
    }

    @Override
    public Product updateProduct(Long productId, String name, String description, Long categoryId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));

        product.update(name, description, category);
        return productRepository.save(product);
    }

    @Override
    public void discontinueProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        product.discontinue();
        productRepository.save(product);
    }

    @Override
    public void publishProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        // Verificar que el producto esté en estado READY
        if (product.getStatus() != ProductStatus.READY) {
            throw new IllegalStateException("Product must be in READY status to be published. Current status: " + product.getStatus());
        }

        // Verificar completeness
        var completeness = productCompletenessRepository.findById(productId)
                .orElseThrow(() -> new IllegalStateException("Product completeness not found"));

        if (!completeness.isReady()) {
            throw new IllegalStateException("Product is not complete. Missing: " +
                    (!completeness.isHasVariants() ? "variants " : "") +
                    (!completeness.isHasPrimaryImage() ? "primary image " : "") +
                    (!completeness.isHasStock() ? "stock " : "") +
                    (!completeness.isHasPrice() ? "price " : ""));
        }

        // Marcar como publicado
        product.markAsPublished(completeness.isHasStock(), completeness.isHasPrice());
        productRepository.save(product);
    }

    @Override
    public void unpublishProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        product.unpublish();
        productRepository.save(product);
    }

    @Override
    public ProductVariant addVariant(Long productId, String sku, Map<String, String> attributes, BigDecimal price) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        // VALIDACIÓN: No permitir agregar variantes si el producto está publicado
        if (product.getStatus() == ProductStatus.PUBLISHED) {
            throw new IllegalStateException(
                "Cannot add variants to a published product. " +
                "Please unpublish the product first using PATCH /api/v1/catalog/products/" + productId + "/unpublish"
            );
        }

        List<Attribute> attrList = attributes.entrySet()
                .stream()
                .map(e -> new Attribute(e.getKey(), e.getValue()))
                .toList();

        ProductVariant variant = new ProductVariant(new Sku(sku), attrList);
        product.addVariant(variant);
        productRepository.save(product);
        productRepository.flush();

        ProductVariant persistedVariant = product.getVariants()
                .stream()
                .filter(v -> v.getSku().equals(variant.getSku()))
                .findFirst()
                .orElseThrow();

        BigDecimal safePrice = (price != null) ? price : BigDecimal.ZERO;

        // Publish VariantCreatedEvent for catalog completeness
        applicationEventPublisher.publishEvent(
                new VariantCreatedEvent(productId, persistedVariant.getId(), persistedVariant.getSku().getValue())
        );

        // Publish event after saving to ensure variant ID is generated
        applicationEventPublisher.publishEvent(
                new VariantAvailableForSaleEvent(productId, persistedVariant.getId(), persistedVariant.getSku().getValue(), safePrice)
        );

        return persistedVariant;
    }

    @Override
    public void removeVariant(Long productId, Long variantId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        // No permitir eliminar variantes si el producto está publicado
        if (product.getStatus() == ProductStatus.PUBLISHED) {
            throw new IllegalStateException(
                "Cannot remove variants from a published product. " +
                "Please unpublish the product first using PATCH /api/v1/catalog/products/" + productId + "/unpublish"
            );
        }

        product.removeVariant(variantId);
        productRepository.save(product);
        productRepository.flush();

        applicationEventPublisher.publishEvent(new VariantRemovedEvent(productId));
    }

    @Override
    public void addImageToProduct(Long productId, String url, String type, int position) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        // No permitir cambiar imagen primaria si el producto está publicado
        if (ImageType.valueOf(type) == ImageType.PRIMARY && product.getStatus() == ProductStatus.PUBLISHED) {
            throw new IllegalStateException(
                "Cannot change primary image of a published product. " +
                "Please unpublish the product first using PATCH /api/v1/catalog/products/" + productId + "/unpublish"
            );
        }

        ProductImage image = new ProductImage(url, ImageType.valueOf(type), position);
        product.addImage(image);
        productRepository.save(product);

        // Si la imagen agregada es PRIMARY, emitir evento
        if (ImageType.valueOf(type) == ImageType.PRIMARY) {
            applicationEventPublisher.publishEvent(
                new PrimaryImageChangedEvent(productId, false)
            );
        }
    }

    @Override
    public void addImageToVariant(Long productId, Long variantId, String url, String type, int position) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        ProductVariant variant = product.getVariants().stream()
                .filter(v -> v.getId().equals(variantId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Variant not found"));

        ProductImage image = new ProductImage(url, ImageType.valueOf(type), position);
        variant.addImage(image);
        productRepository.save(product);

        // Si la imagen agregada es PRIMARY, emitir evento
        if (ImageType.valueOf(type) == ImageType.PRIMARY) {
            applicationEventPublisher.publishEvent(
                new PrimaryImageChangedEvent(productId, true)
            );
        }
    }

    @Override
    public void removeImageFromProduct(Long productId, Long imageId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        // Verificar si la imagen a eliminar es PRIMARY
        boolean wasPrimary = product.getImages().stream()
                .anyMatch(img -> img.getId().equals(imageId) && img.isPrimary());

        // VALIDACIÓN: No permitir eliminar imagen primaria si el producto está publicado
        if (wasPrimary && product.getStatus() == ProductStatus.PUBLISHED) {
            throw new IllegalStateException(
                "Cannot remove primary image from a published product. " +
                "Please unpublish the product first using PATCH /api/v1/catalog/products/" + productId + "/unpublish"
            );
        }

        boolean removed = product.getImages().removeIf(img -> img.getId().equals(imageId));
        if (!removed) {
            throw new IllegalArgumentException("Image not found in product");
        }

        productRepository.save(product);
        productRepository.flush();

        if (wasPrimary) {
            applicationEventPublisher.publishEvent(new PrimaryImageRemovedEvent(productId));
        }
    }

    @Override
    public void removeImageFromVariant(Long productId, Long variantId, Long imageId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        ProductVariant variant = product.getVariants().stream()
                .filter(v -> v.getId().equals(variantId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Variant not found"));

        boolean removed = variant.getImages().removeIf(img -> img.getId().equals(imageId));
        if (!removed) {
            throw new IllegalArgumentException("Image not found in variant");
        }

        productRepository.save(product);
    }

    @Override
    public void changePrimaryImage(Long productId, Long variantId, Long imageId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));

        // No permitir cambiar imagen primaria del producto si está publicado
        if (variantId == null && product.getStatus() == ProductStatus.PUBLISHED) {
            throw new IllegalStateException(
                "Cannot change primary image of a published product. " +
                "Please unpublish the product first using PATCH /api/v1/catalog/products/" + productId + "/unpublish"
            );
        }

        if (variantId != null) {
            ProductVariant variant = product.getVariants().stream()
                    .filter(v -> v.getId().equals(variantId))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Variant not found"));

            variant.changePrimaryImage(imageId);
        } else {
            product.changePrimaryImage(imageId);
        }

        productRepository.save(product);

        applicationEventPublisher.publishEvent(
                new PrimaryImageChangedEvent(productId, variantId != null)
        );
    }

    @Override
    public Category createCategory(String name, Long parentId) {
        Category parent = null;
        if (parentId != null) {
            parent = categoryRepository.findById(parentId)
                    .orElseThrow(() -> new IllegalArgumentException("Parent category not found"));
        }

        Category category = new Category(name, parent);
        return categoryRepository.save(category);
    }


}

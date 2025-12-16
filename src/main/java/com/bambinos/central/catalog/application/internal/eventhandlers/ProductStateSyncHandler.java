package com.bambinos.central.catalog.application.internal.eventhandlers;

import com.bambinos.central.catalog.domain.model.aggregates.Product;
import com.bambinos.central.catalog.domain.model.entities.ProductCompleteness;
import com.bambinos.central.catalog.domain.model.valueobjects.ProductStatus;
import com.bambinos.central.catalog.infrastructure.persistence.jpa.ProductCompletenessRepository;
import com.bambinos.central.catalog.infrastructure.persistence.jpa.ProductRepository;
import com.bambinos.central.pricing.infrastructure.persistence.jpa.PriceRepository;
import com.bambinos.central.shared.domain.model.events.InventoryUpdatedEvent;
import com.bambinos.central.shared.domain.model.events.PriceActivatedEvent;
import com.bambinos.central.shared.domain.model.events.PriceDeactivatedEvent;
import com.bambinos.central.shared.domain.model.events.PrimaryImageChangedEvent;
import com.bambinos.central.shared.domain.model.events.PrimaryImageRemovedEvent;
import com.bambinos.central.shared.domain.model.events.ProductCreatedEvent;
import com.bambinos.central.shared.domain.model.events.VariantCreatedEvent;
import com.bambinos.central.shared.domain.model.events.VariantRemovedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Component
@Transactional
public class ProductStateSyncHandler {
    private final ProductRepository productRepository;
    private final ProductCompletenessRepository productCompletenessRepository;
    private final PriceRepository priceRepository;

    public ProductStateSyncHandler(ProductRepository productRepository, ProductCompletenessRepository productCompletenessRepository, PriceRepository priceRepository) {
        this.productRepository = productRepository;
        this.productCompletenessRepository = productCompletenessRepository;
        this.priceRepository = priceRepository;
    }

    @EventListener
    public void handleProductCreated(ProductCreatedEvent event) {
        ProductCompleteness completeness = new ProductCompleteness(event.productId());
        productCompletenessRepository.save(completeness);
    }

    @EventListener
    public void handleVariantCreated(VariantCreatedEvent event){
        updateCompleteness(event.productId(), true, null, null, null);

    }

    @EventListener
    public void handleVariantRemoved(VariantRemovedEvent event) {
        productRepository.findById(event.productId())
                .ifPresent(product -> {
                    product.getVariants().size();

                    boolean hasVariants = product.hasVariants();

                    if (!hasVariants) {
                        updateCompleteness(event.productId(), false, null, null, null);

                        // Recargar el producto después de actualizar completeness
                        Product refreshedProduct = productRepository.findById(event.productId()).orElse(null);
                        if (refreshedProduct != null && refreshedProduct.getStatus() != ProductStatus.PUBLISHED) {
                            var completeness = productCompletenessRepository.findById(event.productId()).orElse(null);
                            if (completeness != null && !completeness.isReady() && refreshedProduct.getStatus() == ProductStatus.READY) {
                                refreshedProduct.markAsDraft();
                                productRepository.save(refreshedProduct);
                            }
                        }
                    }
                });
    }

    @EventListener
    public void handlePriceActivated(PriceActivatedEvent event) {
        productRepository.findByVariants_Id(event.variantId())
                .ifPresent(product -> {
                    updateCompleteness(product.getId(), null, null, null, true);
                });
    }


    @EventListener
    public void handleInventoryUpdated(InventoryUpdatedEvent event){
        updateCompleteness(event.productId(), null, null, event.availableQty()>0, null);
    }

    @EventListener
    public void handlePrimaryImageChanged(PrimaryImageChangedEvent event){
        if (!event.isVariantLevel()) {
            updateCompleteness(event.productId(), null, true, null, null);
        }
    }

    @EventListener
    public void handlePriceDeactivated(PriceDeactivatedEvent event) {
        productRepository.findByVariants_Id(event.variantId())
                .ifPresent(product -> {
                    var variantIds = product.getVariants().stream()
                            .map(v -> v.getId())
                            .collect(Collectors.toList());

                    long activePricesCount = priceRepository.countByVariantIdInAndActiveTrue(variantIds);

                    if (activePricesCount == 0) {
                        updateCompleteness(product.getId(), null, null, null, false);
                        if (product.getStatus() != ProductStatus.PUBLISHED) {
                            var completeness = productCompletenessRepository.findById(product.getId()).orElse(null);
                            if (completeness != null && !completeness.isReady() && product.getStatus() == ProductStatus.READY) {
                                product.markAsDraft();
                                productRepository.save(product);
                            }
                        }
                    }
                });
    }

    @EventListener
    public void handlePrimaryImageRemoved(PrimaryImageRemovedEvent event) {
        productRepository.findById(event.productId())
                .ifPresent(product -> {
                    product.getImages().size(); // Trigger lazy loading

                    // Verificar si aún tiene imagen primaria
                    boolean hasPrimaryImage = product.hasPrimaryImage();

                    if (!hasPrimaryImage) {
                        updateCompleteness(event.productId(), null, false, null, null);

                        Product refreshedProduct = productRepository.findById(event.productId()).orElse(null);
                        if (refreshedProduct != null && refreshedProduct.getStatus() != ProductStatus.PUBLISHED) {
                            var completeness = productCompletenessRepository.findById(event.productId()).orElse(null);
                            if (completeness != null && !completeness.isReady() && refreshedProduct.getStatus() == ProductStatus.READY) {
                                refreshedProduct.markAsDraft();
                                productRepository.save(refreshedProduct);
                            }
                        }
                    }
                });
    }

    private void updateCompleteness(Long productId, Boolean hasVariants, Boolean hasPrimaryImage, Boolean hasStock, Boolean hasPrice){
        ProductCompleteness completeness = productCompletenessRepository.findById(productId)
                .orElse(new ProductCompleteness(productId));

        if(hasVariants != null) completeness.setHasVariants(hasVariants);
        if(hasPrimaryImage != null) completeness.setHasPrimaryImage(hasPrimaryImage);
        if(hasStock != null) completeness.setHasStock(hasStock);
        if(hasPrice != null) completeness.setHasPrice(hasPrice);

        completeness.validateIsReady();
        productCompletenessRepository.save(completeness);

        productRepository.findById(productId).ifPresent(product -> {
            if(completeness.isReady() && product.getStatus() == ProductStatus.DRAFT){
                product.markAsReady();
                productRepository.save(product);
            }
        });
    }

}

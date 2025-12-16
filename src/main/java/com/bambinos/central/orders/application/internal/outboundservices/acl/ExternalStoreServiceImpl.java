package com.bambinos.central.orders.application.internal.outboundservices.acl;

import com.bambinos.central.store.domain.services.StoreQueryService;
import org.springframework.stereotype.Service;

/**
 * Implementación del ACL para comunicación con Store Bounded Context
 */
@Service
public class ExternalStoreServiceImpl implements ExternalStoreService {

    private final StoreQueryService storeQueryService;

    public ExternalStoreServiceImpl(StoreQueryService storeQueryService) {
        this.storeQueryService = storeQueryService;
    }

    @Override
    public boolean isStoreActiveAndAvailable(Long storeId) {
        if (storeId == null) {
            return false;
        }

        return storeQueryService.getStoreById(storeId)
                .map(store -> store.isActive())
                .orElse(false);
    }

    @Override
    public String getStoreName(Long storeId) {
        if (storeId == null) {
            return null;
        }

        return storeQueryService.getStoreById(storeId)
                .map(store -> store.getName())
                .orElse(null);
    }
}


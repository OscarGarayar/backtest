package com.bambinos.central.store.domain.services;

import com.bambinos.central.store.domain.model.aggregates.Store;
import com.bambinos.central.store.domain.model.valueobjects.StoreStatus;

import java.util.List;
import java.util.Optional;

public interface StoreQueryService {

    Optional<Store> getStoreById(Long storeId);

    Optional<Store> getStoreByName(String name);

    List<Store> getAllStores();

    List<Store> getActiveStores();

    List<Store> getStoresByStatus(StoreStatus status);

    long countActiveStores();

    long countStoresByStatus(StoreStatus status);

    boolean existsByName(String name);
}


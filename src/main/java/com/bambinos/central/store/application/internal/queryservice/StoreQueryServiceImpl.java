package com.bambinos.central.store.application.internal.queryservice;

import com.bambinos.central.store.domain.model.aggregates.Store;
import com.bambinos.central.store.domain.model.valueobjects.StoreStatus;
import com.bambinos.central.store.domain.services.StoreQueryService;
import com.bambinos.central.store.infrastructure.persistence.jpa.StoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class StoreQueryServiceImpl implements StoreQueryService {

    private final StoreRepository storeRepository;

    public StoreQueryServiceImpl(StoreRepository storeRepository) {
        this.storeRepository = storeRepository;
    }

    @Override
    public Optional<Store> getStoreById(Long storeId) {
        return storeRepository.findById(storeId);
    }

    @Override
    public Optional<Store> getStoreByName(String name) {
        return storeRepository.findByName(name);
    }

    @Override
    public List<Store> getAllStores() {
        return storeRepository.findAll();
    }

    @Override
    public List<Store> getActiveStores() {
        return storeRepository.findByStatusOrderByNameAsc(StoreStatus.ACTIVE);
    }

    @Override
    public List<Store> getStoresByStatus(StoreStatus status) {
        return storeRepository.findByStatus(status);
    }

    @Override
    public long countActiveStores() {
        return storeRepository.countByStatus(StoreStatus.ACTIVE);
    }

    @Override
    public long countStoresByStatus(StoreStatus status) {
        return storeRepository.countByStatus(status);
    }

    @Override
    public boolean existsByName(String name) {
        return storeRepository.existsByName(name);
    }
}


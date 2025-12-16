package com.bambinos.central.store.infrastructure.persistence.jpa;

import com.bambinos.central.store.domain.model.aggregates.Store;
import com.bambinos.central.store.domain.model.valueobjects.StoreStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StoreRepository extends JpaRepository<Store, Long> {

    List<Store> findByStatus(StoreStatus status);

    List<Store> findByStatusOrderByNameAsc(StoreStatus status);

    Optional<Store> findByName(String name);

    boolean existsByName(String name);

    long countByStatus(StoreStatus status);
}


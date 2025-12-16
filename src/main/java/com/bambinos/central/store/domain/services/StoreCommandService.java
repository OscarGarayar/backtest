package com.bambinos.central.store.domain.services;

import com.bambinos.central.store.domain.model.aggregates.Store;
import com.bambinos.central.store.domain.model.commands.*;

import java.util.Optional;

public interface StoreCommandService {

    Store createStore(CreateStoreCommand command);

    Optional<Store> updateStore(UpdateStoreCommand command);

    Optional<Store> activateStore(ActivateStoreCommand command);

    Optional<Store> deactivateStore(DeactivateStoreCommand command);
}


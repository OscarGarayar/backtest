package com.bambinos.central.store.application.internal.commandservice;

import com.bambinos.central.store.domain.model.aggregates.Store;
import com.bambinos.central.store.domain.model.commands.*;
import com.bambinos.central.store.domain.model.valueobjects.Address;
import com.bambinos.central.store.domain.model.valueobjects.ContactInfo;
import com.bambinos.central.store.domain.model.valueobjects.StoreStatus;
import com.bambinos.central.store.domain.services.StoreCommandService;
import com.bambinos.central.store.infrastructure.persistence.jpa.StoreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class StoreCommandServiceImpl implements StoreCommandService {

    private static final int MAX_STORES = 3;

    private final StoreRepository storeRepository;

    public StoreCommandServiceImpl(StoreRepository storeRepository) {
        this.storeRepository = storeRepository;
    }

    @Override
    public Store createStore(CreateStoreCommand command) {

        long totalStores = storeRepository.count();
        if (totalStores >= MAX_STORES) {
            throw new IllegalStateException("Cannot create more than " + MAX_STORES + " stores");
        }

        if (storeRepository.existsByName(command.name())) {
            throw new IllegalArgumentException("Store with name '" + command.name() + "' already exists");
        }

        Address address = new Address(
                command.street(),
                command.city(),
                command.state(),
                command.postalCode(),
                command.country()
        );

        ContactInfo contactInfo = new ContactInfo(
                command.phoneNumber(),
                command.email()
        );

        Store store = new Store(
                command.name(),
                address,
                contactInfo,
                command.businessHours()
        );

        if (command.description() != null && !command.description().isBlank()) {
            store.updateDescription(command.description());
        }

        return storeRepository.save(store);
    }

    @Override
    public Optional<Store> updateStore(UpdateStoreCommand command) {
        return storeRepository.findById(command.storeId())
                .map(store -> {
                    // Validar nombre único si se está cambiando
                    if (command.name() != null && !command.name().equals(store.getName())) {
                        if (storeRepository.existsByName(command.name())) {
                            throw new IllegalArgumentException("Store with name '" + command.name() + "' already exists");
                        }
                    }

                    // Crear nuevos value objects si se proporcionan datos
                    Address address = null;
                    if (command.street() != null || command.city() != null) {
                        address = new Address(
                                command.street() != null ? command.street() : store.getAddress().getStreet(),
                                command.city() != null ? command.city() : store.getAddress().getCity(),
                                command.state() != null ? command.state() : store.getAddress().getState(),
                                command.postalCode() != null ? command.postalCode() : store.getAddress().getPostalCode(),
                                command.country() != null ? command.country() : store.getAddress().getCountry()
                        );
                    }

                    ContactInfo contactInfo = null;
                    if (command.phoneNumber() != null || command.email() != null) {
                        contactInfo = new ContactInfo(
                                command.phoneNumber() != null ? command.phoneNumber() : store.getContactInfo().getPhoneNumber(),
                                command.email() != null ? command.email() : store.getContactInfo().getEmail()
                        );
                    }

                    // Actualizar información
                    store.updateInformation(
                            command.name(),
                            address,
                            contactInfo,
                            command.businessHours()
                    );

                    if (command.description() != null) {
                        store.updateDescription(command.description());
                    }

                    return storeRepository.save(store);
                });
    }

    @Override
    public Optional<Store> activateStore(ActivateStoreCommand command) {
        return storeRepository.findById(command.storeId())
                .map(store -> {
                    store.activate();
                    return storeRepository.save(store);
                });
    }

    @Override
    public Optional<Store> deactivateStore(DeactivateStoreCommand command) {
        return storeRepository.findById(command.storeId())
                .map(store -> {
                    // Validar que al menos una tienda permanezca activa
                    long activeStores = storeRepository.countByStatus(StoreStatus.ACTIVE);
                    if (activeStores <= 1 && store.isActive()) {
                        throw new IllegalStateException("Cannot deactivate the last active store. At least one store must remain active.");
                    }

                    store.deactivate();
                    return storeRepository.save(store);
                });
    }
}


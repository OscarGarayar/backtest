package com.bambinos.central.store.interfaces.rest.transform;

import com.bambinos.central.store.domain.model.aggregates.Store;
import com.bambinos.central.store.interfaces.rest.resources.response.StoreResource;

public class StoreResourceFromEntityAssembler {

    public static StoreResource toResourceFromEntity(Store store) {
        return new StoreResource(
                store.getId(),
                store.getName(),
                store.getAddress().getStreet(),
                store.getAddress().getCity(),
                store.getAddress().getState(),
                store.getAddress().getPostalCode(),
                store.getAddress().getCountry(),
                store.getAddress().getFullAddress(),
                store.getContactInfo().getPhoneNumber(),
                store.getContactInfo().getEmail(),
                store.getBusinessHours(),
                store.getStatus().name(),
                store.getDescription()
        );
    }
}


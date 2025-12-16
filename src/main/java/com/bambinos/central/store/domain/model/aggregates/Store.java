package com.bambinos.central.store.domain.model.aggregates;

import com.bambinos.central.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;
import com.bambinos.central.store.domain.model.valueobjects.Address;
import com.bambinos.central.store.domain.model.valueobjects.ContactInfo;
import com.bambinos.central.store.domain.model.valueobjects.StoreStatus;
import jakarta.persistence.*;
import lombok.Getter;

@Getter
@Entity
@Table(name = "stores")
public class Store extends AuditableAbstractAggregateRoot<Store> {

    @Column(nullable = false, length = 100)
    private String name;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "street", column = @Column(name = "address_street")),
        @AttributeOverride(name = "city", column = @Column(name = "address_city")),
        @AttributeOverride(name = "state", column = @Column(name = "address_state")),
        @AttributeOverride(name = "postalCode", column = @Column(name = "address_postal_code")),
        @AttributeOverride(name = "country", column = @Column(name = "address_country"))
    })
    private Address address;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "phoneNumber", column = @Column(name = "contact_phone")),
        @AttributeOverride(name = "email", column = @Column(name = "contact_email"))
    })
    private ContactInfo contactInfo;

    @Column(name = "business_hours", length = 200)
    private String businessHours;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StoreStatus status;

    @Column(length = 500)
    private String description;

    protected Store() {}

    public Store(String name, Address address, ContactInfo contactInfo, String businessHours) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Store name cannot be null or empty");
        }
        if (address == null) {
            throw new IllegalArgumentException("Address cannot be null");
        }
        if (contactInfo == null) {
            throw new IllegalArgumentException("Contact info cannot be null");
        }

        this.name = name;
        this.address = address;
        this.contactInfo = contactInfo;
        this.businessHours = businessHours;
        this.status = StoreStatus.ACTIVE;
    }

    public void updateInformation(String name, Address address, ContactInfo contactInfo, String businessHours) {
        if (name != null && !name.isBlank()) {
            this.name = name;
        }
        if (address != null) {
            this.address = address;
        }
        if (contactInfo != null) {
            this.contactInfo = contactInfo;
        }
        if (businessHours != null) {
            this.businessHours = businessHours;
        }
    }

    public void updateDescription(String description) {
        this.description = description;
    }

    public void activate() {
        if (this.status == StoreStatus.ACTIVE) {
            throw new IllegalStateException("Store is already active");
        }
        this.status = StoreStatus.ACTIVE;
    }

    public void deactivate() {
        if (this.status == StoreStatus.INACTIVE) {
            throw new IllegalStateException("Store is already inactive");
        }
        this.status = StoreStatus.INACTIVE;
    }

    public boolean isActive() {
        return this.status == StoreStatus.ACTIVE;
    }

    public boolean canBeSelected() {
        return this.status == StoreStatus.ACTIVE;
    }
}


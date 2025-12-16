package com.bambinos.central.store.domain.model.valueobjects;

import jakarta.persistence.Embeddable;
import lombok.Getter;

@Embeddable
@Getter
public class ContactInfo {
    private String phoneNumber;
    private String email;

    protected ContactInfo() {}

    public ContactInfo(String phoneNumber, String email) {
        if (phoneNumber == null || phoneNumber.isBlank()) {
            throw new IllegalArgumentException("Phone number cannot be null or empty");
        }
        this.phoneNumber = phoneNumber;
        this.email = email;
    }
}


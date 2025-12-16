package com.bambinos.central.customer.domain.model.entity;

import com.bambinos.central.customer.domain.model.aggregate.Customer;
import com.bambinos.central.customer.domain.model.commands.CreateAddressCommand;
import com.bambinos.central.customer.domain.model.commands.UpdateCustomerCommand;
import com.bambinos.central.shared.domain.model.entities.AuditableModel;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Getter
@Entity
public class Address extends AuditableModel {
    private String street;
    private String city;
    private String state;
    private String postalCode;
    private String country;

    private boolean isDefault;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    protected Address(){}

    public Address(CreateAddressCommand command, Customer customer){
        this.street = command.street().trim();
        this.city = command.city().trim();
        this.state = (command.state()!=null) ? command.state().trim() : null;
        this.postalCode = (command.postalCode()!=null) ? command.postalCode().trim() : null;
        this.country = command.country().trim();
        this.isDefault = false;
        this.customer = customer;
    }
    public void setDefault(boolean isDefault) {
        this.isDefault = isDefault;
    }
}

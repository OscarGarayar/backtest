package com.bambinos.central.customer.domain.model.aggregate;

import com.bambinos.central.customer.domain.model.commands.CreateCustomerCommand;
import com.bambinos.central.customer.domain.model.commands.UpdateCustomerCommand;
import com.bambinos.central.customer.domain.model.entity.Address;
import com.bambinos.central.customer.domain.model.valueobject.ContactInfo;
import com.bambinos.central.customer.domain.model.valueobject.DocumentIdent;
import com.bambinos.central.customer.domain.model.valueobject.FullName;
import com.bambinos.central.shared.domain.model.aggregates.AuditableAbstractAggregateRoot;
import jakarta.persistence.*;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Entity
public class Customer extends AuditableAbstractAggregateRoot<Customer> {
    @Embedded
    private FullName fullName;
    @Embedded
    private DocumentIdent documentIdent;
    @Embedded
    private ContactInfo contactInfo;

    @Column(nullable = false, unique = true)
    private Long userId;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<Address> addresses = new ArrayList<>();

    protected Customer() {}

    public Customer(CreateCustomerCommand command, Long user){
        if(user == null){
            throw new IllegalArgumentException("User ID cannot be null");
        }
        this.userId = user;
        this.fullName = new FullName(command.firstName(), command.lastName());
        this.documentIdent = new DocumentIdent(command.documentType(), command.documentNumber());
        this.contactInfo = new ContactInfo(command.email(), command.phoneNumber());
    }
    public void update(UpdateCustomerCommand command){
        if(command.firstName() != null && !command.firstName().isBlank()){
            this.fullName.setFirstName(command.firstName().trim());
        }
        if(command.lastName() != null && !command.lastName().isBlank()){
            this.fullName.setLastName(command.lastName().trim());
        }
        if(command.email() != null && !command.email().isBlank()){
            this.contactInfo.setEmail(command.email().trim());
        }
        if(command.phoneNumber() != null && !command.phoneNumber().isBlank()){
            this.contactInfo.setPhone(command.phoneNumber().trim());
        }
    }

    public void addAddress(Address address){
        address.setCustomer(this);
        this.addresses.add(address);
    }

    public void removeAddress(Address address){
        this.addresses.remove(address);
        address.setCustomer(null);
    }
    public void setDefaultAddress(Address address) {
        for (Address addr : this.addresses) {
            addr.setDefault(false);
        }
        address.setDefault(true);
    }

}

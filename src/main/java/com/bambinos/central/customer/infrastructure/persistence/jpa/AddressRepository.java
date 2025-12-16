package com.bambinos.central.customer.infrastructure.persistence.jpa;

import com.bambinos.central.customer.domain.model.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findByCustomerId(Long customerId);
    Optional<Long> countByCustomerId(Long customerId);
    List<Address> findByCustomerIdAndIsDefaultTrue(Long customerId);
}

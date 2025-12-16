package com.bambinos.central.customer.infrastructure.persistence.jpa;

import com.bambinos.central.customer.domain.model.aggregate.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByUserId(Long userId);
    boolean existsByContactInfoEmail(String email);
}

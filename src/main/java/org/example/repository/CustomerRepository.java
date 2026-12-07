package org.example.repository;

import org.example.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for customer data management operations.
 */
public interface CustomerRepository extends JpaRepository<Customer, String> {
}

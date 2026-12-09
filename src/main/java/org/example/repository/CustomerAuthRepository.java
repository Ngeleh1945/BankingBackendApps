package org.example.repository;

import java.util.Optional;
import org.example.entity.CustomerCredential;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository interface for managing customer authentication data and credentials.
 */
public interface CustomerAuthRepository extends JpaRepository<CustomerCredential, String> {

  /**
   * Finds user credentials by username.
   *
   * @param username the username to search for
   * @return an Optional containing the CustomerCredential if found, or empty otherwise
   */
  Optional<CustomerCredential> findByUsername(String username);
}

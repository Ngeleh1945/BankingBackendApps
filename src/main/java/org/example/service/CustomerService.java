package org.example.service;

import org.example.dto.request.CustomerRequest;
import org.example.dto.response.CustomerResponse;
import org.springframework.security.core.Authentication;

/**
 * Service interface for managing customer data.
 */
public interface CustomerService {

  /**
   * Registers a new customer in the system.
   *
   * @param request        the customer registration details
   * @param authentication the current authentication context of the acting user or teller
   * @return the registered customer details as a {@link CustomerResponse}
   */
  CustomerResponse registerCustomer(CustomerRequest request, Authentication authentication);
}
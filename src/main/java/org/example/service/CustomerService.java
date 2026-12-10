package org.example.service;

import java.util.List;
import org.example.dto.request.CustomerRequest;
import org.example.dto.response.CustomerResponse;
import org.example.entity.Customer;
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

  /**
   * Retrieves all customers from the system.
   *
   * @return a list of {@link CustomerResponse} objects representing all customers
   */
  List<CustomerResponse> findAllCustomers();

  /**
   * Retrieves a customer record matching the given NIK.
   *
   * @param nik the national identity number (NIK) of the customer to find
   * @return the matching {@link Customer} entity
   */
  Customer findCustomerById(String nik);

  /**
   * Updates an existing customer's information in the system.
   *
   * @param nik            the national identity number (NIK) used to look up the customer
   * @param request        the updated customer details
   * @param authentication the current authentication context of the acting user or teller
   * @return the updated customer details as a {@link CustomerResponse}
   */
  CustomerResponse updateCustomer(String nik, CustomerRequest request,
                                  Authentication authentication);

  /**
   * Deletes or deactivates an existing customer record from the system.
   *
   * @param nik        the customer details identifying the record to remove
   * @param authentication the current authentication context of the acting user or teller
   */
  void deleteCustomer(String nik, Authentication authentication);
}
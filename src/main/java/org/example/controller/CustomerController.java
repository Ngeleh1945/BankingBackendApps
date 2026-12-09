package org.example.controller;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.dto.common.ApiResponse;
import org.example.dto.request.CustomerRequest;
import org.example.dto.response.CustomerResponse;
import org.example.entity.Customer;
import org.example.enums.CustomerMessage;
import org.example.service.CustomerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for handling customer-related endpoints.
 */
@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {
  private final CustomerService customerService;

  /**
   * Registers a new customer.
   *
   * @param request        the customer registration request payload
   * @param authentication the current authentication object ({@code null} if the endpoint
   *                      is public)
   * @return a {@link ResponseEntity} containing an {@link ApiResponse} with
   *                      {@link CustomerResponse} and HTTP status {@code 201 CREATED}
   */
  @PostMapping("/register")
  public ResponseEntity<ApiResponse<CustomerResponse>> registerCustomer(
      @RequestBody
      CustomerRequest request,
      Authentication authentication
  ) {
    CustomerResponse response = customerService.registerCustomer(request, authentication);

    ApiResponse<CustomerResponse> apiResponse = ApiResponse
        .<CustomerResponse>builder()
        .success(true)
        .message(CustomerMessage.SUCCESSFULLY.getDesc())
        .data(response)
        .build();

    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(apiResponse);
  }

  /**
   * Retrieves all registered customers wrapped in a standard API response.
   *
   * @return a {@link ResponseEntity} containing an {@link ApiResponse} with the list of customers
   */
  @GetMapping
  public ResponseEntity<ApiResponse<List<CustomerResponse>>> showAllCustomer() {
    List<CustomerResponse> response = customerService.findAllCustomers();

    ApiResponse<List<CustomerResponse>> apiResponse = ApiResponse
        .<List<CustomerResponse>>builder()
        .success(true)
        .message(CustomerMessage.RETRIEVE_SUCCESS.getDesc())
        .data(response)
        .build();

    return ResponseEntity.ok(apiResponse);
  }

  /**
   * Retrieves a customer's details by NIK.
   *
   * @param nik the national identity number (NIK) of the customer to look up
   * @return a {@link ResponseEntity} containing an {@link ApiResponse} with the matching customer
   */
  @GetMapping("/{nik}")
  public ResponseEntity<ApiResponse<Customer>> findCustomerByNik(@PathVariable String nik) {
    Customer response = customerService.findCustomerById(nik);

    ApiResponse<Customer> apiResponse = ApiResponse
        .<Customer>builder()
        .success(true)
        .message(CustomerMessage.RETRIEVE_SUCCESS.getDesc())
        .data(response)
        .build();

    return ResponseEntity.ok(apiResponse);
  }

  /**
   * Updates an existing customer's profile information by NIK.
   *
   * @param nik            the national identity number (NIK) of the customer to update
   * @param request        the validated customer details to apply
   * @param authentication the current authentication context of the acting user or teller
   * @return a {@link ResponseEntity} containing
   *                      an {@link ApiResponse} with the updated customer data
   */
  @PutMapping("/{nik}")
  public ResponseEntity<ApiResponse<CustomerResponse>> updateCustomer(
      @PathVariable String nik,
      @Valid @RequestBody CustomerRequest request,
      Authentication authentication
  ) {
    CustomerResponse response = customerService.updateCustomer(nik, request, authentication);

    ApiResponse<CustomerResponse> apiResponse = ApiResponse
        .<CustomerResponse>builder()
        .success(true)
        .message(CustomerMessage.UPDATE_SUCCESSFULLY.getDesc())
        .data(response)
        .build();

    return ResponseEntity.ok(apiResponse);
  }

  /**
   * Deletes an existing customer identified by NIK.
   *
   * @param nik            the national identity number (NIK) of the customer to delete
   * @param authentication the current authentication context of the acting user or teller
   * @return a {@link ResponseEntity} with no content upon successful deletion
   */
  @DeleteMapping("/{nik}")
  public ResponseEntity<ApiResponse<Void>> deleteCustomer(
      @PathVariable("nik") String nik,
      Authentication authentication) {
    customerService.deleteCustomer(nik, authentication);
    return ResponseEntity.noContent().build();
  }
}

package org.example.service.implementation;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.request.CustomerRequest;
import org.example.dto.response.CustomerResponse;
import org.example.entity.Customer;
import org.example.enums.CustomerMessage;
import org.example.repository.CustomerRepository;
import org.example.service.AuthorizationValidatorService;
import org.example.service.CustomerService;
import org.example.service.EmailValidationService;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Service implementation for managing customer data.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

  private final CustomerRepository customerRepository;
  private final AuthorizationValidatorService validatorService;
  private final EmailValidationService emailValidationService;

  @Override
  @Transactional
  public CustomerResponse registerCustomer(
      @NonNull CustomerRequest request,
      Authentication authentication
  ) {
    log.info("Starting customer registration");

    validatorService.validateRolePermission(authentication, "register customer");

    if (customerRepository.existsById(request.getNik())) {
      log.warn("Customer registration rejected: NIK already exists");
      throw new IllegalStateException(
          CustomerMessage.ALREADY_EXIST.format(request.getNik())
      );
    }

    String email = request.getEmailAddress();
    emailValidationService.validateEmail(email);

    Customer customer = mapToEntity(request, new Customer());
    customer.setNik(request.getNik());
    customerRepository.save(customer);

    log.info("Customer registered successfully");

    return CustomerResponse.builder()
        .nik(customer.getNik())
        .fullName(customer.getFullName())
        .placeOfBirth(customer.getPlaceOfBirth())
        .dateOfBirth(customer.getDateOfBirth())
        .phoneNumber(customer.getPhoneNumber())
        .gender(customer.getGender())
        .identityAddress(customer.getIdentityAddress())
        .currentAddress(customer.getCurrentAddress())
        .emailAddress(customer.getEmailAddress())
        .nationality(customer.getNationality())
        .maritalStatus(customer.getMaritalStatus())
        .motherMaidenName(customer.getMotherMaidenName())
        .build();
  }

  @Override
  public List<CustomerResponse> findAllCustomers() {
    log.debug("Fetching all customer records");

    List<CustomerResponse> customers = customerRepository.findAll()
        .stream()
        .map(customer -> CustomerResponse.builder()
            .nik(customer.getNik())
            .fullName(customer.getFullName())
            .placeOfBirth(customer.getPlaceOfBirth())
            .dateOfBirth(customer.getDateOfBirth())
            .phoneNumber(customer.getPhoneNumber())
            .gender(customer.getGender())
            .identityAddress(customer.getIdentityAddress())
            .currentAddress(customer.getCurrentAddress())
            .emailAddress(customer.getEmailAddress())
            .nationality(customer.getNationality())
            .maritalStatus(customer.getMaritalStatus())
            .motherMaidenName(customer.getMotherMaidenName())
            .updatedAt(customer.getUpdatedAt())
            .createdAt(customer.getCreatedAt())
            .build())
        .toList();

    log.debug("Successfully retrieved {} customer records", customers.size());

    return customers;
  }

  @Override
  public Customer findCustomerById(String nik) {
    return customerRepository.findById(nik)
        .orElseThrow(() -> new IllegalArgumentException(
            CustomerMessage.NOT_FOUND.format(nik)
        ));
  }

  @Override
  @Transactional
  public CustomerResponse updateCustomer(
      String nik,
      @NonNull CustomerRequest request,
      Authentication authentication
  ) {
    log.info("Starting customer update");

    validatorService.validateRolePermission(authentication, "modify customer");

    Customer customer = customerRepository.findById(nik)
        .orElseThrow(() -> {
          log.warn("Customer update failed: customer record not found");
          return new EntityNotFoundException(
              CustomerMessage.NOT_FOUND.format(nik)
          );
        });

    if (!Objects.equals(customer.getEmailAddress(), request.getEmailAddress())) {
      emailValidationService.validateEmail(request.getEmailAddress());
    }

    mapToEntity(request, customer);
    customerRepository.save(customer);

    log.info("Customer updated successfully");

    return CustomerResponse.builder()
        .nik(customer.getNik())
        .fullName(customer.getFullName())
        .placeOfBirth(customer.getPlaceOfBirth())
        .dateOfBirth(customer.getDateOfBirth())
        .phoneNumber(customer.getPhoneNumber())
        .gender(customer.getGender())
        .identityAddress(customer.getIdentityAddress())
        .currentAddress(customer.getCurrentAddress())
        .emailAddress(customer.getEmailAddress())
        .nationality(customer.getNationality())
        .maritalStatus(customer.getMaritalStatus())
        .build();
  }

  @Override
  @Transactional
  public void deleteCustomer(String customerId, Authentication authentication) {
    log.info("Starting customer deletion");

    validatorService.validateRolePermission(authentication, "delete customer");

    Customer customer = customerRepository.findById(customerId)
        .orElseThrow(() -> {
          log.warn("Customer deletion failed: customer record not found");
          return new EntityNotFoundException(
              CustomerMessage.NOT_FOUND.format(customerId)
          );
        });

    customerRepository.delete(customer);

    log.info("Customer deleted successfully");
  }

  private @NonNull Customer mapToEntity(
      @NonNull CustomerRequest request,
      @NonNull Customer customer
  ) {
    customer.setFullName(request.getFullName());
    customer.setPlaceOfBirth(request.getPlaceOfBirth());
    customer.setDateOfBirth(request.getDateOfBirth());
    customer.setPhoneNumber(request.getPhoneNumber());
    customer.setGender(request.getGender());
    customer.setIdentityAddress(request.getIdentityAddress());
    customer.setCurrentAddress(request.getCurrentAddress());
    customer.setEmailAddress(request.getEmailAddress());
    customer.setNationality(request.getNationality());
    customer.setMaritalStatus(request.getMaritalStatus());
    customer.setMotherMaidenName(request.getMotherMaidenName());

    return customer;
  }
}
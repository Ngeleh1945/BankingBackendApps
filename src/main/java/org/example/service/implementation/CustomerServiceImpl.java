package org.example.service.implementation;

import lombok.RequiredArgsConstructor;
import org.example.dto.request.CustomerRequest;
import org.example.dto.response.CustomerResponse;
import org.example.entity.Customer;
import org.example.enums.CustomerMessage;
import org.example.repository.CustomerRepository;
import org.example.service.CustomerService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Service implementation for managing customer data.
 */
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {
  private final AuthorizationValidatorServiceImpl validatorService;
  private final CustomerRepository customerRepository;

  @Override
  public CustomerResponse registerCustomer(CustomerRequest request, Authentication authentication) {
    validatorService.validateRolePermission(authentication, "Add customer");

    if (customerRepository.existsById(request.getNik())) {
      throw new IllegalStateException(
          CustomerMessage.ALREADY_EXIST.format(request.getNik())
      );
    }

    Customer customer = new Customer();
    customer.setNik(request.getNik());
    customer.setFullName(request.getFullName());
    customer.setPlaceOfBirth(request.getPlaceOfBirth());
    customer.setDateOfBirth(request.getDateOfBirth());
    customer.setPhoneNumber(request.getPhoneNumber());
    customer.setGender(request.getGender());
    customer.setIdentityAddress(request.getIdentityAddress());
    customer.setCurrentAddress(request.getCurrentAddress());
    customer.setEmailAddress(request.getEmailAddress());
    customer.setNationality(request.getNationality());
    customer.setMotherMaidenName(request.getMotherMaidenName());

    customerRepository.save(customer);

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
        .motherMaidenName(customer.getMotherMaidenName())
        .build();
  }
}

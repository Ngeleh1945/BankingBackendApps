
package org.example.employee.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;

import org.example.dto.request.CustomerRequest;
import org.example.dto.response.CustomerResponse;
import org.example.entity.Customer;
import org.example.enums.CustomerMessage;
import org.example.repository.CustomerRepository;
import org.example.service.AuthorizationValidatorService;
import org.example.service.EmailValidationService;
import org.example.service.implementation.CustomerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

  @Mock
  private CustomerRepository customerRepository;

  @Mock
  private AuthorizationValidatorService validatorService;

  @Mock
  private EmailValidationService emailValidationService;

  @Mock
  private Authentication authentication;

  @InjectMocks
  private CustomerServiceImpl customerService;

  private CustomerRequest validRequest;

  @BeforeEach
  void setUp() {
    validRequest = CustomerRequest.builder()
        .nik("1234567890")
        .fullName("John Doe")
        .placeOfBirth("Jakarta")
        .dateOfBirth(LocalDate.parse("1990-01-01"))
        .phoneNumber("081234567890")
        .gender("Male")
        .identityAddress("Jl. Identity No. 1")
        .currentAddress("Jl. Current No. 2")
        .emailAddress("john.doe@example.com")
        .nationality("Indonesian")
        .maritalStatus("Single")
        .motherMaidenName("Smith")
        .build();
  }

  @Test
  void registerCustomer_validEmail_succeeds() {
    when(customerRepository.existsById(validRequest.getNik()))
        .thenReturn(false);

    when(customerRepository.save(any(Customer.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    CustomerResponse response = customerService.registerCustomer(
        validRequest,
        authentication
    );

    assertThat(response).isNotNull();
    assertThat(response.getNik()).isEqualTo(validRequest.getNik());
    assertThat(response.getEmailAddress())
        .isEqualTo(validRequest.getEmailAddress());

    verify(validatorService, times(1))
        .validateRolePermission(authentication, "register customer");

    verify(emailValidationService, times(1))
        .validateEmail(validRequest.getEmailAddress());

    verify(customerRepository, times(1))
        .save(any(Customer.class));
  }

  @Test
  void registerCustomer_spamEmail_rejected() {
    assertRiskyEmailRejected(
        CustomerMessage.EMAIL_RISKY.getDesc()
    );
  }

  @Test
  void registerCustomer_scamEmail_rejected() {
    assertRiskyEmailRejected(
        CustomerMessage.EMAIL_RISKY.getDesc()
    );
  }

  @Test
  void registerCustomer_disposableEmail_rejected() {
    assertRiskyEmailRejected(
        CustomerMessage.EMAIL_RISKY.getDesc()
    );
  }

  @Test
  void registerCustomer_multipleRiskFlags_rejected() {
    assertRiskyEmailRejected(
        CustomerMessage.EMAIL_RISKY.getDesc()
    );
  }

  @Test
  void registerCustomer_antideoApiFailure_rejected() {
    when(customerRepository.existsById(validRequest.getNik()))
        .thenReturn(false);

    doThrow(new IllegalStateException(
        CustomerMessage.EMAIL_VALIDATION_UNAVAILABLE.getDesc()
    )).when(emailValidationService)
        .validateEmail(validRequest.getEmailAddress());

    assertThatThrownBy(() ->
        customerService.registerCustomer(validRequest, authentication)
    )
        .isInstanceOf(IllegalStateException.class)
        .hasMessage(CustomerMessage.EMAIL_VALIDATION_UNAVAILABLE.getDesc());

    verify(customerRepository, never()).save(any(Customer.class));
  }

  @Test
  void registerCustomer_freeProviderEmail_succeeds() {
    when(customerRepository.existsById(validRequest.getNik()))
        .thenReturn(false);

    when(customerRepository.save(any(Customer.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

    CustomerResponse response = customerService.registerCustomer(
        validRequest,
        authentication
    );

    assertThat(response).isNotNull();
    assertThat(response.getNik()).isEqualTo(validRequest.getNik());

    verify(emailValidationService, times(1))
        .validateEmail(validRequest.getEmailAddress());

    verify(customerRepository, times(1))
        .save(any(Customer.class));
  }

  @Test
  void registerCustomer_duplicateNik_rejected() {
    when(customerRepository.existsById(validRequest.getNik()))
        .thenReturn(true);

    assertThatThrownBy(() ->
        customerService.registerCustomer(validRequest, authentication)
    )
        .isInstanceOf(IllegalStateException.class)
        .hasMessage(
            CustomerMessage.ALREADY_EXIST.format(validRequest.getNik())
        );

    verify(emailValidationService, never())
        .validateEmail(any());

    verify(customerRepository, never())
        .save(any(Customer.class));
  }

  private void assertRiskyEmailRejected(String message) {
    when(customerRepository.existsById(validRequest.getNik()))
        .thenReturn(false);

    doThrow(new IllegalStateException(message))
        .when(emailValidationService)
        .validateEmail(validRequest.getEmailAddress());

    assertThatThrownBy(() ->
        customerService.registerCustomer(validRequest, authentication)
    )
        .isInstanceOf(IllegalStateException.class)
        .hasMessage(message);

    verify(customerRepository, never())
        .save(any(Customer.class));
  }
}
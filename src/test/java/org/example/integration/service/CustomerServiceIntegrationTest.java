package org.example.integration.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.persistence.EntityNotFoundException;
import java.time.LocalDate;
import java.util.List;
import org.example.dto.request.CustomerRequest;
import org.example.dto.response.CustomerResponse;
import org.example.entity.Customer;
import org.example.enums.CustomerMessage;
import org.example.repository.CustomerRepository;
import org.example.service.CustomerService;
import org.example.service.EmailValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
class CustomerServiceIntegrationTest extends AbstractServiceIntegrationTest {

  @Autowired
  private CustomerService customerService;

  @Autowired
  private CustomerRepository customerRepository;

  @MockitoBean
  private EmailValidationService emailValidationService;

  private Authentication adminAuth;

  @BeforeEach
  void setUp() {
    adminAuth = new TestingAuthenticationToken("admin", "password",
        List.of(new SimpleGrantedAuthority("Super Admin")));

    Mockito.doNothing().when(emailValidationService).validateEmail(Mockito.anyString());
  }

  private CustomerRequest createValidRequest(String nik, String email) {
    return CustomerRequest.builder()
        .nik(nik)
        .fullName("John Doe")
        .placeOfBirth("Jakarta")
        .dateOfBirth(LocalDate.of(1990, 5, 15))
        .phoneNumber("081234567890")
        .gender("MALE")
        .identityAddress("Jl. Identity No. 1")
        .currentAddress("Jl. Current No. 1")
        .emailAddress(email)
        .nationality("Indonesian")
        .maritalStatus("SINGLE")
        .motherMaidenName("MotherName")
        .build();
  }

  @Test
  @DisplayName("registerCustomer - successfully creates new customer with valid auth")
  void registerCustomer_success() {
    CustomerRequest request = createValidRequest("NIK001", "john@example.com");

    CustomerResponse response = customerService.registerCustomer(request, adminAuth);

    assertThat(response).isNotNull();
    assertThat(response.getNik()).isEqualTo("NIK001");
    assertThat(response.getFullName()).isEqualTo("John Doe");
    assertThat(response.getEmailAddress()).isEqualTo("john@example.com");

    Customer saved = customerRepository.findById("NIK001").orElseThrow();
    assertThat(saved.getNik()).isEqualTo("NIK001");
    assertThat(saved.getFullName()).isEqualTo("John Doe");
    assertThat(saved.getEmailAddress()).isEqualTo("john@example.com");
  }

  @Test
  @DisplayName("registerCustomer - throws exception when NIK already exists")
  void registerCustomer_duplicateNik_throwsException() {
    CustomerRequest request1 = createValidRequest("NIK001", "john@example.com");
    customerService.registerCustomer(request1, adminAuth);

    CustomerRequest request2 = createValidRequest("NIK001", "jane@example.com");

    assertThatThrownBy(() -> customerService.registerCustomer(request2, adminAuth))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(CustomerMessage.ALREADY_EXIST.format("NIK001"));
  }

  @Test
  @DisplayName("registerCustomer - throws exception when email validation fails")
  void registerCustomer_invalidEmail_throwsException() {
    CustomerRequest request = createValidRequest("NIK001", "invalid-email");
    Mockito.doThrow(new IllegalArgumentException("Invalid email format"))
        .when(emailValidationService).validateEmail("invalid-email");

    assertThatThrownBy(() -> customerService.registerCustomer(request, adminAuth))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Invalid email format");
  }

  @Test
  @DisplayName("registerCustomer - throws exception when email is risky")
  void registerCustomer_riskyEmail_throwsException() {
    CustomerRequest request = createValidRequest("NIK001", "risky@example.com");
    Mockito.doThrow(new IllegalStateException(CustomerMessage.EMAIL_RISKY.getDesc()))
        .when(emailValidationService).validateEmail("risky@example.com");

    assertThatThrownBy(() -> customerService.registerCustomer(request, adminAuth))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(CustomerMessage.EMAIL_RISKY.getDesc());
  }

  @Test
  @DisplayName("registerCustomer - throws exception when unauthorized")
  void registerCustomer_unauthorized_throwsException() {
    CustomerRequest request = createValidRequest("NIK001", "john@example.com");
    Authentication unauthorizedAuth = new TestingAuthenticationToken("user", "password",
        List.of(new SimpleGrantedAuthority("User")));

    assertThatThrownBy(() -> customerService.registerCustomer(request, unauthorizedAuth))
        .isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
  }

  @Test
  @DisplayName("findAllCustomers - returns all customers")
  void findAllCustomers_success() {
    CustomerRequest request1 = createValidRequest("NIK001", "john@example.com");
    CustomerRequest request2 = createValidRequest("NIK002", "jane@example.com");
    customerService.registerCustomer(request1, adminAuth);
    customerService.registerCustomer(request2, adminAuth);

    List<CustomerResponse> all = customerService.findAllCustomers();

    assertThat(all).hasSize(2);
    assertThat(all).extracting(CustomerResponse::getNik)
        .containsExactlyInAnyOrder("NIK001", "NIK002");
  }

  @Test
  @DisplayName("findAllCustomers - returns empty list when no customers")
  void findAllCustomers_empty() {
    List<CustomerResponse> all = customerService.findAllCustomers();
    assertThat(all).isEmpty();
  }

  @Test
  @DisplayName("findCustomerById - returns customer when found")
  void findCustomerById_success() {
    CustomerRequest request = createValidRequest("NIK001", "john@example.com");
    customerService.registerCustomer(request, adminAuth);

    Customer found = customerService.findCustomerById("NIK001");

    assertThat(found).isNotNull();
    assertThat(found.getNik()).isEqualTo("NIK001");
    assertThat(found.getFullName()).isEqualTo("John Doe");
  }

  @Test
  @DisplayName("findCustomerById - throws exception when not found")
  void findCustomerById_notFound_throwsException() {
    assertThatThrownBy(() -> customerService.findCustomerById("NONEXISTENT"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining(CustomerMessage.NOT_FOUND.format("NONEXISTENT"));
  }

  @Test
  @DisplayName("updateCustomer - successfully updates customer with valid auth")
  void updateCustomer_success() {
    CustomerRequest request = createValidRequest("NIK001", "john@example.com");
    customerService.registerCustomer(request, adminAuth);

    CustomerRequest updateRequest = CustomerRequest.builder()
        .nik("NIK001")
        .fullName("John Updated")
        .placeOfBirth("Bandung")
        .dateOfBirth(LocalDate.of(1990, 5, 15))
        .phoneNumber("081234567891")
        .gender("MALE")
        .identityAddress("Jl. Updated No. 2")
        .currentAddress("Jl. Updated No. 2")
        .emailAddress("john.updated@example.com")
        .nationality("Indonesian")
        .maritalStatus("MARRIED")
        .motherMaidenName("MotherName")
        .build();

    CustomerResponse response = customerService.updateCustomer("NIK001", updateRequest, adminAuth);

    assertThat(response.getFullName()).isEqualTo("John Updated");
    assertThat(response.getEmailAddress()).isEqualTo("john.updated@example.com");
    assertThat(response.getMaritalStatus()).isEqualTo("MARRIED");

    Customer updated = customerRepository.findById("NIK001").orElseThrow();
    assertThat(updated.getFullName()).isEqualTo("John Updated");
    assertThat(updated.getEmailAddress()).isEqualTo("john.updated@example.com");
  }

  @Test
  @DisplayName("updateCustomer - throws exception when customer not found")
  void updateCustomer_notFound_throwsException() {
    CustomerRequest request = createValidRequest("NIK001", "john@example.com");

    assertThatThrownBy(() -> customerService.updateCustomer("NONEXISTENT", request, adminAuth))
        .isInstanceOf(EntityNotFoundException.class)
        .hasMessageContaining(CustomerMessage.NOT_FOUND.format("NONEXISTENT"));
  }

  @Test
  @DisplayName("updateCustomer - throws exception when email changed and validation fails")
  void updateCustomer_invalidEmail_throwsException() {
    CustomerRequest request = createValidRequest("NIK001", "john@example.com");
    customerService.registerCustomer(request, adminAuth);

    CustomerRequest updateRequest = CustomerRequest.builder()
        .nik("NIK001")
        .fullName("John Updated")
        .placeOfBirth("Bandung")
        .dateOfBirth(LocalDate.of(1990, 5, 15))
        .phoneNumber("081234567891")
        .gender("MALE")
        .identityAddress("Jl. Updated No. 2")
        .currentAddress("Jl. Updated No. 2")
        .emailAddress("invalid-email")
        .nationality("Indonesian")
        .maritalStatus("MARRIED")
        .motherMaidenName("MotherName")
        .build();

    Mockito.doThrow(new IllegalArgumentException("Invalid email format"))
        .when(emailValidationService).validateEmail("invalid-email");

    assertThatThrownBy(() -> customerService.updateCustomer("NIK001", updateRequest, adminAuth))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Invalid email format");
  }

  @Test
  @DisplayName("updateCustomer - does not validate email when unchanged")
  void updateCustomer_unchangedEmail_noValidation() {
    CustomerRequest request = createValidRequest("NIK001", "john@example.com");
    customerService.registerCustomer(request, adminAuth);

    CustomerRequest updateRequest = CustomerRequest.builder()
        .nik("NIK001")
        .fullName("John Updated")
        .placeOfBirth("Bandung")
        .dateOfBirth(LocalDate.of(1990, 5, 15))
        .phoneNumber("081234567891")
        .gender("MALE")
        .identityAddress("Jl. Updated No. 2")
        .currentAddress("Jl. Updated No. 2")
        .emailAddress("john@example.com") // Same email
        .nationality("Indonesian")
        .maritalStatus("MARRIED")
        .motherMaidenName("MotherName")
        .build();

    Mockito.reset(emailValidationService);
    Mockito.doNothing().when(emailValidationService).validateEmail(Mockito.anyString());

    CustomerResponse response = customerService.updateCustomer("NIK001", updateRequest, adminAuth);

    assertThat(response.getFullName()).isEqualTo("John Updated");
    Mockito.verify(emailValidationService, Mockito.never()).validateEmail(Mockito.anyString());
  }

  @Test
  @DisplayName("updateCustomer - throws exception when unauthorized")
  void updateCustomer_unauthorized_throwsException() {
    CustomerRequest request = createValidRequest("NIK001", "john@example.com");
    customerService.registerCustomer(request, adminAuth);

    CustomerRequest updateRequest = CustomerRequest.builder()
        .nik("NIK001")
        .fullName("John Updated")
        .placeOfBirth("Bandung")
        .dateOfBirth(LocalDate.of(1990, 5, 15))
        .phoneNumber("081234567891")
        .gender("MALE")
        .identityAddress("Jl. Updated No. 2")
        .currentAddress("Jl. Updated No. 2")
        .emailAddress("john.updated@example.com")
        .nationality("Indonesian")
        .maritalStatus("MARRIED")
        .motherMaidenName("MotherName")
        .build();

    Authentication unauthorizedAuth = new TestingAuthenticationToken("user", "password",
        List.of(new SimpleGrantedAuthority("User")));

    assertThatThrownBy(() -> customerService.updateCustomer("NIK001", updateRequest, unauthorizedAuth))
        .isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
  }

  @Test
  @DisplayName("deleteCustomer - successfully deletes customer with valid auth")
  void deleteCustomer_success() {
    CustomerRequest request = createValidRequest("NIK001", "john@example.com");
    customerService.registerCustomer(request, adminAuth);

    customerService.deleteCustomer("NIK001", adminAuth);

    assertThat(customerRepository.findById("NIK001")).isEmpty();
  }

  @Test
  @DisplayName("deleteCustomer - throws exception when customer not found")
  void deleteCustomer_notFound_throwsException() {
    assertThatThrownBy(() -> customerService.deleteCustomer("NONEXISTENT", adminAuth))
        .isInstanceOf(EntityNotFoundException.class)
        .hasMessageContaining(CustomerMessage.NOT_FOUND.format("NONEXISTENT"));
  }

  @Test
  @DisplayName("deleteCustomer - throws exception when unauthorized")
  void deleteCustomer_unauthorized_throwsException() {
    CustomerRequest request = createValidRequest("NIK001", "john@example.com");
    customerService.registerCustomer(request, adminAuth);

    Authentication unauthorizedAuth = new TestingAuthenticationToken("user", "password",
        List.of(new SimpleGrantedAuthority("User")));

    assertThatThrownBy(() -> customerService.deleteCustomer("NIK001", unauthorizedAuth))
        .isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
  }
}
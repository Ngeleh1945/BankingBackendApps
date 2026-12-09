package org.example.integration.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import org.example.entity.Customer;
import org.example.repository.CustomerRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
class CustomerRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private CustomerRepository customerRepository;

  private Customer createCustomer(String nik, String fullName) {
    Customer customer = new Customer();
    customer.setNik(nik);
    customer.setFullName(fullName);
    customer.setPlaceOfBirth("Jakarta");
    customer.setDateOfBirth(LocalDate.of(1990, 1, 1));
    customer.setPhoneNumber("081234567890");
    customer.setGender("MALE");
    customer.setIdentityAddress("Jl. Identity No. 1");
    customer.setCurrentAddress("Jl. Current No. 1");
    customer.setEmailAddress("test@example.com");
    customer.setNationality("Indonesian");
    customer.setMaritalStatus("SINGLE");
    customer.setMotherMaidenName("MotherName");
    return customer;
  }

  @Test
  @DisplayName("Save and find customer by NIK")
  void saveAndFindByNik() {
    Customer customer = createCustomer("NIK001", "John Doe");

    Customer saved = customerRepository.save(customer);

    assertThat(saved).isNotNull();
    assertThat(saved.getNik()).isEqualTo("NIK001");
    assertThat(saved.getFullName()).isEqualTo("John Doe");

    Customer found = customerRepository.findById("NIK001").orElse(null);
    assertThat(found).isNotNull();
    assertThat(found.getFullName()).isEqualTo("John Doe");
    assertThat(found.getEmailAddress()).isEqualTo("test@example.com");
  }

  @Test
  @DisplayName("Find all customers")
  void findAll() {
    Customer c1 = createCustomer("NIK001", "John Doe");
    Customer c2 = createCustomer("NIK002", "Jane Smith");

    customerRepository.save(c1);
    customerRepository.save(c2);

    List<Customer> all = customerRepository.findAll();
    assertThat(all).hasSize(2);
  }

  @Test
  @DisplayName("Update customer")
  void updateCustomer() {
    Customer customer = createCustomer("NIK001", "John Doe");
    customerRepository.save(customer);

    Customer found = customerRepository.findById("NIK001").orElseThrow();
    found.setFullName("John Updated");
    found.setEmailAddress("updated@example.com");
    customerRepository.save(found);

    Customer updated = customerRepository.findById("NIK001").orElseThrow();
    assertThat(updated.getFullName()).isEqualTo("John Updated");
    assertThat(updated.getEmailAddress()).isEqualTo("updated@example.com");
  }

  @Test
  @DisplayName("Delete customer")
  void deleteCustomer() {
    Customer customer = createCustomer("NIK001", "John Doe");
    customerRepository.save(customer);

    customerRepository.deleteById("NIK001");

    assertThat(customerRepository.findById("NIK001")).isEmpty();
  }

  @Test
  @DisplayName("Find by non-existent NIK returns empty")
  void findByNonExistentNik() {
    assertThat(customerRepository.findById("NONEXISTENT")).isEmpty();
  }

  @Test
  @DisplayName("Exists by NIK")
  void existsByNik() {
    Customer customer = createCustomer("NIK001", "John Doe");
    customerRepository.save(customer);

    assertThat(customerRepository.existsById("NIK001")).isTrue();
    assertThat(customerRepository.existsById("NONEXISTENT")).isFalse();
  }
}
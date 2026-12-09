package org.example.integration.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.example.entity.CustomerCredential;
import org.example.repository.CustomerAuthRepository;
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
class CustomerAuthRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private CustomerAuthRepository customerAuthRepository;

  private CustomerCredential createCredential(String credentialId, String username, String nik) {
    CustomerCredential credential = new CustomerCredential();
    credential.setCredentialId(credentialId);
    credential.setUsername(username);
    credential.setPassword("hashedPassword123");
    credential.setNik(nik);
    credential.setServiceType("MOBILE_BANKING");
    return credential;
  }

  @Test
  @DisplayName("Save and find credential by credentialId")
  void saveAndFindByCredentialId() {
    CustomerCredential credential = createCredential("CRED001", "johndoe", "NIK001");

    CustomerCredential saved = customerAuthRepository.save(credential);

    assertThat(saved).isNotNull();
    assertThat(saved.getCredentialId()).isEqualTo("CRED001");

    CustomerCredential found = customerAuthRepository.findById("CRED001").orElse(null);
    assertThat(found).isNotNull();
    assertThat(found.getUsername()).isEqualTo("johndoe");
    assertThat(found.getNik()).isEqualTo("NIK001");
    assertThat(found.getServiceType()).isEqualTo("MOBILE_BANKING");
  }

  @Test
  @DisplayName("Find credential by username")
  void findByUsername() {
    CustomerCredential c1 = createCredential("CRED001", "johndoe", "NIK001");
    CustomerCredential c2 = createCredential("CRED002", "janesmith", "NIK002");

    customerAuthRepository.save(c1);
    customerAuthRepository.save(c2);

    CustomerCredential found = customerAuthRepository.findByUsername("johndoe").orElse(null);
    assertThat(found).isNotNull();
    assertThat(found.getCredentialId()).isEqualTo("CRED001");
    assertThat(found.getUsername()).isEqualTo("johndoe");
    assertThat(found.getNik()).isEqualTo("NIK001");
  }

  @Test
  @DisplayName("Find by non-existent username returns empty")
  void findByNonExistentUsername() {
    assertThat(customerAuthRepository.findByUsername("nonexistent")).isEmpty();
  }

  @Test
  @DisplayName("Find all credentials")
  void findAll() {
    CustomerCredential c1 = createCredential("CRED001", "johndoe", "NIK001");
    CustomerCredential c2 = createCredential("CRED002", "janesmith", "NIK002");

    customerAuthRepository.save(c1);
    customerAuthRepository.save(c2);

    List<CustomerCredential> all = customerAuthRepository.findAll();
    assertThat(all).hasSize(2);
  }

  @Test
  @DisplayName("Update credential")
  void updateCredential() {
    CustomerCredential credential = createCredential("CRED001", "johndoe", "NIK001");
    customerAuthRepository.save(credential);

    CustomerCredential found = customerAuthRepository.findById("CRED001").orElseThrow();
    found.setPassword("newHashedPassword456");
    found.setServiceType("INTERNET_BANKING");
    customerAuthRepository.save(found);

    CustomerCredential updated = customerAuthRepository.findById("CRED001").orElseThrow();
    assertThat(updated.getPassword()).isEqualTo("newHashedPassword456");
    assertThat(updated.getServiceType()).isEqualTo("INTERNET_BANKING");
  }

  @Test
  @DisplayName("Delete credential")
  void deleteCredential() {
    CustomerCredential credential = createCredential("CRED001", "johndoe", "NIK001");
    customerAuthRepository.save(credential);

    customerAuthRepository.deleteById("CRED001");

    assertThat(customerAuthRepository.findById("CRED001")).isEmpty();
  }

  @Test
  @DisplayName("Exists by credentialId")
  void existsByCredentialId() {
    CustomerCredential credential = createCredential("CRED001", "johndoe", "NIK001");
    customerAuthRepository.save(credential);

    assertThat(customerAuthRepository.existsById("CRED001")).isTrue();
    assertThat(customerAuthRepository.existsById("NONEXISTENT")).isFalse();
  }
}
package org.example.integration.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.example.entity.RoleAccount;
import org.example.repository.RoleAccountRepository;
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
class RoleAccountRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private RoleAccountRepository roleAccountRepository;

  @Test
  @DisplayName("Save and find role account by role ID")
  void saveAndFindByRoleId() {
    RoleAccount role = new RoleAccount();
    role.setRoleId("ADM");
    role.setDescription("Administrator");

    RoleAccount saved = roleAccountRepository.save(role);

    assertThat(saved).isNotNull();
    assertThat(saved.getRoleId()).isEqualTo("ADM");

    RoleAccount found = roleAccountRepository.findById("ADM").orElse(null);
    assertThat(found).isNotNull();
    assertThat(found.getDescription()).isEqualTo("Administrator");
  }

  @Test
  @DisplayName("Find role account by description")
  void findByDescription() {
    RoleAccount role1 = new RoleAccount();
    role1.setRoleId("ADM");
    role1.setDescription("Administrator");

    RoleAccount role2 = new RoleAccount();
    role2.setRoleId("USR");
    role2.setDescription("User");

    roleAccountRepository.save(role1);
    roleAccountRepository.save(role2);

    RoleAccount found = roleAccountRepository.findByDescription("Administrator").orElse(null);
    assertThat(found).isNotNull();
    assertThat(found.getRoleId()).isEqualTo("ADM");
    assertThat(found.getDescription()).isEqualTo("Administrator");
  }

  @Test
  @DisplayName("Find by non-existent description returns empty")
  void findByNonExistentDescription() {
    assertThat(roleAccountRepository.findByDescription("NonExistent")).isEmpty();
  }

  @Test
  @DisplayName("Find all role accounts")
  void findAll() {
    RoleAccount role1 = new RoleAccount();
    role1.setRoleId("ADM");
    role1.setDescription("Administrator");

    RoleAccount role2 = new RoleAccount();
    role2.setRoleId("USR");
    role2.setDescription("User");

    RoleAccount role3 = new RoleAccount();
    role3.setRoleId("MGR");
    role3.setDescription("Manager");

    roleAccountRepository.save(role1);
    roleAccountRepository.save(role2);
    roleAccountRepository.save(role3);

    List<RoleAccount> all = roleAccountRepository.findAll();
    assertThat(all).hasSize(3);
  }

  @Test
  @DisplayName("Update role account description")
  void updateRole() {
    RoleAccount role = new RoleAccount();
    role.setRoleId("ADM");
    role.setDescription("Administrator");
    roleAccountRepository.save(role);

    RoleAccount found = roleAccountRepository.findById("ADM").orElseThrow();
    found.setDescription("Super Administrator");
    roleAccountRepository.save(found);

    RoleAccount updated = roleAccountRepository.findById("ADM").orElseThrow();
    assertThat(updated.getDescription()).isEqualTo("Super Administrator");
  }

  @Test
  @DisplayName("Delete role account")
  void deleteByRoleId() {
    RoleAccount role = new RoleAccount();
    role.setRoleId("ADM");
    role.setDescription("Administrator");
    roleAccountRepository.save(role);

    roleAccountRepository.deleteById("ADM");

    assertThat(roleAccountRepository.findById("ADM")).isEmpty();
  }
}
package org.example.integration.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import org.example.dto.response.ShowAccountEmployeeResponse;
import org.example.entity.Employee;
import org.example.entity.EmployeeAccount;
import org.example.entity.RoleAccount;
import org.example.repository.EmployeeAccountRepository;
import org.example.repository.EmployeeRepository;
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
class EmployeeAccountRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private EmployeeAccountRepository employeeAccountRepository;

  @Autowired
  private EmployeeRepository employeeRepository;

  @Autowired
  private RoleAccountRepository roleAccountRepository;

  private RoleAccount createRole(String roleId, String description) {
    RoleAccount role = new RoleAccount();
    role.setRoleId(roleId);
    role.setDescription(description);
    return roleAccountRepository.save(role);
  }

  private Employee createEmployee(String employeeId, String fullName, String position) {
    Employee employee = new Employee();
    employee.setEmployeeId(employeeId);
    employee.setNik("NIK" + employeeId);
    employee.setFullName(fullName);
    employee.setGender("MALE");
    employee.setPlaceOfBirth("Jakarta");
    employee.setDateOfBirth(java.time.LocalDate.of(1985, 5, 15));
    employee.setAddress("Jl. Employee No. 1");
    employee.setPhoneNumber("081234567890");
    employee.setPosition(position);
    employee.setBankNames("Bank A");
    employee.setAccountNumber("ACC123456");
    employee.setNpwp("NPWP123456789");
    return employeeRepository.save(employee);
  }

  private EmployeeAccount createEmployeeAccount(String employeeId, String username, String roleId) {
    EmployeeAccount account = new EmployeeAccount();
    account.setEmployeeId(employeeId);
    account.setUsername(username);
    account.setPassword("hashedPassword123");
    account.setRoleId(roleId);
    account.setCreatedAt(Instant.now());
    account.setUpdatedAt(Instant.now());
    return account;
  }

  @Test
  @DisplayName("Save and find employee account by employeeId")
  void saveAndFindByEmployeeId() {
    RoleAccount role = createRole("ADM", "Administrator");
    Employee employee = createEmployee("EMP001", "John Doe", "MANAGER");
    EmployeeAccount account = createEmployeeAccount("EMP001", "johndoe", "ADM");

    EmployeeAccount saved = employeeAccountRepository.save(account);

    assertThat(saved).isNotNull();
    assertThat(saved.getEmployeeId()).isEqualTo("EMP001");
    assertThat(saved.getUsername()).isEqualTo("johndoe");
    assertThat(saved.getRoleId()).isEqualTo("ADM");

    EmployeeAccount found = employeeAccountRepository.findById("EMP001").orElse(null);
    assertThat(found).isNotNull();
    assertThat(found.getUsername()).isEqualTo("johndoe");
  }

  @Test
  @DisplayName("Find employee account by username")
  void findByUsername() {
    RoleAccount role = createRole("ADM", "Administrator");
    Employee employee = createEmployee("EMP001", "John Doe", "MANAGER");
    EmployeeAccount account = createEmployeeAccount("EMP001", "johndoe", "ADM");
    employeeAccountRepository.save(account);

    EmployeeAccount found = employeeAccountRepository.findByUsername("johndoe").orElse(null);
    assertThat(found).isNotNull();
    assertThat(found.getEmployeeId()).isEqualTo("EMP001");
    assertThat(found.getUsername()).isEqualTo("johndoe");
  }

  @Test
  @DisplayName("Find by non-existent username returns empty")
  void findByNonExistentUsername() {
    assertThat(employeeAccountRepository.findByUsername("nonexistent")).isEmpty();
  }

  @Test
  @DisplayName("Exists by username")
  void existsByUsername() {
    RoleAccount role = createRole("ADM", "Administrator");
    Employee employee = createEmployee("EMP001", "John Doe", "MANAGER");
    EmployeeAccount account = createEmployeeAccount("EMP001", "johndoe", "ADM");
    employeeAccountRepository.save(account);

    assertThat(employeeAccountRepository.existsByUsername("johndoe")).isTrue();
    assertThat(employeeAccountRepository.existsByUsername("nonexistent")).isFalse();
  }

  @Test
  @DisplayName("findEmployeeAccounts returns DTO projection with joined data")
  void findEmployeeAccounts() {
    RoleAccount role1 = createRole("ADM", "Administrator");
    RoleAccount role2 = createRole("USR", "User");

    Employee emp1 = createEmployee("EMP001", "John Doe", "MANAGER");
    Employee emp2 = createEmployee("EMP002", "Jane Smith", "TELLER");

    EmployeeAccount acc1 = createEmployeeAccount("EMP001", "johndoe", "ADM");
    EmployeeAccount acc2 = createEmployeeAccount("EMP002", "janesmith", "USR");

    employeeAccountRepository.save(acc1);
    employeeAccountRepository.save(acc2);

    List<ShowAccountEmployeeResponse> result = employeeAccountRepository.findEmployeeAccounts();

    assertThat(result).hasSize(2);

    ShowAccountEmployeeResponse resp1 = result.get(0);
    assertThat(resp1.getEmployeeId()).isEqualTo("EMP001");
    assertThat(resp1.getFullName()).isEqualTo("John Doe");
    assertThat(resp1.getUsername()).isEqualTo("johndoe");
    assertThat(resp1.getPosition()).isEqualTo("MANAGER");
    assertThat(resp1.getDescription()).isEqualTo("Administrator");
    assertThat(resp1.getCreatedAt()).isNotNull();
    assertThat(resp1.getUpdatedAt()).isNotNull();

    ShowAccountEmployeeResponse resp2 = result.get(1);
    assertThat(resp2.getEmployeeId()).isEqualTo("EMP002");
    assertThat(resp2.getFullName()).isEqualTo("Jane Smith");
    assertThat(resp2.getUsername()).isEqualTo("janesmith");
    assertThat(resp2.getPosition()).isEqualTo("TELLER");
    assertThat(resp2.getDescription()).isEqualTo("User");
  }

  @Test
  @DisplayName("findEmployeeAccounts returns empty list when no data")
  void findEmployeeAccountsEmpty() {
    List<ShowAccountEmployeeResponse> result = employeeAccountRepository.findEmployeeAccounts();
    assertThat(result).isEmpty();
  }

  @Test
  @DisplayName("Find all employee accounts")
  void findAll() {
    RoleAccount role = createRole("ADM", "Administrator");
    Employee emp1 = createEmployee("EMP001", "John Doe", "MANAGER");
    Employee emp2 = createEmployee("EMP002", "Jane Smith", "TELLER");

    EmployeeAccount acc1 = createEmployeeAccount("EMP001", "johndoe", "ADM");
    EmployeeAccount acc2 = createEmployeeAccount("EMP002", "janesmith", "ADM");

    employeeAccountRepository.save(acc1);
    employeeAccountRepository.save(acc2);

    List<EmployeeAccount> all = employeeAccountRepository.findAll();
    assertThat(all).hasSize(2);
  }

  @Test
  @DisplayName("Update employee account")
  void updateEmployeeAccount() {
    RoleAccount role = createRole("ADM", "Administrator");
    Employee employee = createEmployee("EMP001", "John Doe", "MANAGER");
    EmployeeAccount account = createEmployeeAccount("EMP001", "johndoe", "ADM");
    employeeAccountRepository.save(account);

    EmployeeAccount found = employeeAccountRepository.findById("EMP001").orElseThrow();
    found.setPassword("newHashedPassword456");
    found.setRoleId("USR");
    employeeAccountRepository.save(found);

    EmployeeAccount updated = employeeAccountRepository.findById("EMP001").orElseThrow();
    assertThat(updated.getPassword()).isEqualTo("newHashedPassword456");
    assertThat(updated.getRoleId()).isEqualTo("USR");
  }

  @Test
  @DisplayName("Delete employee account")
  void deleteEmployeeAccount() {
    RoleAccount role = createRole("ADM", "Administrator");
    Employee employee = createEmployee("EMP001", "John Doe", "MANAGER");
    EmployeeAccount account = createEmployeeAccount("EMP001", "johndoe", "ADM");
    employeeAccountRepository.save(account);

    employeeAccountRepository.deleteById("EMP001");

    assertThat(employeeAccountRepository.findById("EMP001")).isEmpty();
  }

  @Test
  @DisplayName("Find by non-existent employeeId returns empty")
  void findByNonExistentEmployeeId() {
    assertThat(employeeAccountRepository.findById("NONEXISTENT")).isEmpty();
  }
}
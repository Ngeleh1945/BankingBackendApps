package org.example.integration.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;
import org.example.entity.Employee;
import org.example.repository.EmployeeRepository;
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
class EmployeeRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private EmployeeRepository employeeRepository;

  private Employee createEmployee(String employeeId, String nik, String fullName) {
    Employee employee = new Employee();
    employee.setEmployeeId(employeeId);
    employee.setNik(nik);
    employee.setFullName(fullName);
    employee.setGender("MALE");
    employee.setPlaceOfBirth("Jakarta");
    employee.setDateOfBirth(LocalDate.of(1985, 5, 15));
    employee.setAddress("Jl. Employee No. 1");
    employee.setPhoneNumber("081234567890");
    employee.setPosition("TELLER");
    employee.setBankNames("Bank A, Bank B");
    employee.setAccountNumber("ACC123456");
    employee.setNpwp("NPWP123456789");
    return employee;
  }

  @Test
  @DisplayName("Save and find employee by employeeId")
  void saveAndFindByEmployeeId() {
    Employee employee = createEmployee("EMP001", "NIK001", "John Doe");

    Employee saved = employeeRepository.save(employee);

    assertThat(saved).isNotNull();
    assertThat(saved.getEmployeeId()).isEqualTo("EMP001");

    Employee found = employeeRepository.findById("EMP001").orElse(null);
    assertThat(found).isNotNull();
    assertThat(found.getNik()).isEqualTo("NIK001");
    assertThat(found.getFullName()).isEqualTo("John Doe");
  }

  @Test
  @DisplayName("Find employee by NIK using custom query")
  void findByNik() {
    Employee e1 = createEmployee("EMP001", "NIK001", "John Doe");
    Employee e2 = createEmployee("EMP002", "NIK002", "Jane Smith");

    employeeRepository.save(e1);
    employeeRepository.save(e2);

    Employee found = employeeRepository.findByNik("NIK001").orElse(null);
    assertThat(found).isNotNull();
    assertThat(found.getEmployeeId()).isEqualTo("EMP001");
    assertThat(found.getNik()).isEqualTo("NIK001");
    assertThat(found.getFullName()).isEqualTo("John Doe");
  }

  @Test
  @DisplayName("Exists by NIK returns true when exists")
  void existsByNik() {
    Employee employee = createEmployee("EMP001", "NIK001", "John Doe");
    employeeRepository.save(employee);

    assertThat(employeeRepository.existsByNik("NIK001")).isTrue();
    assertThat(employeeRepository.existsByNik("NONEXISTENT")).isFalse();
  }

  @Test
  @DisplayName("Find by non-existent NIK returns empty")
  void findByNonExistentNik() {
    assertThat(employeeRepository.findByNik("NONEXISTENT")).isEmpty();
  }

  @Test
  @DisplayName("Find all employees")
  void findAll() {
    Employee e1 = createEmployee("EMP001", "NIK001", "John Doe");
    Employee e2 = createEmployee("EMP002", "NIK002", "Jane Smith");

    employeeRepository.save(e1);
    employeeRepository.save(e2);

    List<Employee> all = employeeRepository.findAll();
    assertThat(all).hasSize(2);
  }

  @Test
  @DisplayName("Update employee")
  void updateEmployee() {
    Employee employee = createEmployee("EMP001", "NIK001", "John Doe");
    employeeRepository.save(employee);

    Employee found = employeeRepository.findById("EMP001").orElseThrow();
    found.setFullName("John Updated");
    found.setPosition("MANAGER");
    employeeRepository.save(found);

    Employee updated = employeeRepository.findById("EMP001").orElseThrow();
    assertThat(updated.getFullName()).isEqualTo("John Updated");
    assertThat(updated.getPosition()).isEqualTo("MANAGER");
  }

  @Test
  @DisplayName("Delete employee")
  void deleteEmployee() {
    Employee employee = createEmployee("EMP001", "NIK001", "John Doe");
    employeeRepository.save(employee);

    employeeRepository.deleteById("EMP001");

    assertThat(employeeRepository.findById("EMP001")).isEmpty();
  }

  @Test
  @DisplayName("Find by non-existent employeeId returns empty")
  void findByNonExistentEmployeeId() {
    assertThat(employeeRepository.findById("NONEXISTENT")).isEmpty();
  }
}
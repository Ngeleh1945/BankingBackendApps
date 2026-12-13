package org.example.integration.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import jakarta.persistence.EntityNotFoundException;
import org.example.dto.request.AddEmployeeRequest;
import org.example.dto.response.AddEmployeeResponse;
import org.example.dto.response.GetEmployeeByIdResponse;
import org.example.dto.response.ShowEmployeeResponse;
import org.example.entity.Employee;
import org.example.entity.EmployeeAccount;
import org.example.entity.RoleAccount;
import org.example.enums.EmployeeMessage;
import org.example.repository.EmployeeAccountRepository;
import org.example.repository.EmployeeRepository;
import org.example.repository.RoleAccountRepository;
import org.example.service.EmailValidationService;
import org.example.service.EmployeeManagementService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

class EmployeeManagementServiceIntegrationTest extends AbstractServiceIntegrationTest {

  @Autowired
  private EmployeeManagementService employeeManagementService;

  @Autowired
  private EmployeeRepository employeeRepository;

  @Autowired
  private EmployeeAccountRepository employeeAccountRepository;

  @Autowired
  private RoleAccountRepository roleAccountRepository;

  @MockitoBean
  private EmailValidationService emailValidationService;

  // =========================================================
  // TEST FIXTURES
  // =========================================================

  private AddEmployeeRequest createValidRequest(String nik) {
    return AddEmployeeRequest.builder()
        .nik(nik)
        .fullName("John Doe")
        .gender("MALE")
        .placeOfBirth("Bandung")
        .dateOfBirth(LocalDate.of(1990, 5, 15))
        .address("Jl. Test No. 1")
        .phoneNumber("081234567890")
        .position("TELLER")
        .bankNames("Bank B")
        .accountNumber("ACC999")
        .npwp("NPWP999")
        .build();
  }

  private Authentication setUpAdmin() {
    createAdminRole();

    Employee adminEmployee = createAdminEmployee();
    createAdminAccount(adminEmployee);

    return new TestingAuthenticationToken(
        "admin",
        "password",
        List.of(new SimpleGrantedAuthority("Super Admin"))
    );
  }

  private void createAdminRole() {
    RoleAccount role = new RoleAccount();
    role.setRoleId("R01");
    role.setDescription("Super Admin");

    roleAccountRepository.save(role);
  }

  private Employee createAdminEmployee() {
    Employee employee = new Employee();
    employee.setEmployeeId("BRM1");
    employee.setNik("ADMIN001");
    employee.setFullName("Admin User");
    employee.setGender("MALE");
    employee.setPlaceOfBirth("Jakarta");
    employee.setDateOfBirth(LocalDate.of(1980, 1, 1));
    employee.setAddress("Admin Address");
    employee.setPhoneNumber("08111111111");
    employee.setPosition("SUPER_ADMIN");
    employee.setBankNames("Bank A");
    employee.setAccountNumber("ACC001");
    employee.setNpwp("NPWP001");

    return employeeRepository.save(employee);
  }

  private void createAdminAccount(Employee employee) {
    EmployeeAccount account = new EmployeeAccount();
    account.setEmployeeId(employee.getEmployeeId());
    account.setUsername("admin");
    account.setPassword("password");
    account.setRoleId("R01");

    employeeAccountRepository.save(account);
  }

  private void createUserAccount(String employeeId) {
    RoleAccount role = new RoleAccount();
    role.setRoleId("R02");
    role.setDescription("User");

    roleAccountRepository.save(role);

    EmployeeAccount account = new EmployeeAccount();
    account.setEmployeeId(employeeId);
    account.setUsername("johndoe");
    account.setPassword("password");
    account.setRoleId("R02");

    employeeAccountRepository.save(account);
  }

  private void createHumanResourceAccount(String employeeId) {
    RoleAccount role = new RoleAccount();
    role.setRoleId("R03");
    role.setDescription("Human Resource");

    roleAccountRepository.save(role);

    EmployeeAccount account = new EmployeeAccount();
    account.setEmployeeId(employeeId);
    account.setUsername("hruser");
    account.setPassword("password");
    account.setRoleId("R03");

    employeeAccountRepository.save(account);
  }

  private Authentication createUserAuthentication() {
    return new TestingAuthenticationToken(
        "user",
        "password",
        List.of(new SimpleGrantedAuthority("User"))
    );
  }

  private Authentication createHumanResourceAuthentication() {
    return new TestingAuthenticationToken(
        "hruser",
        "password",
        List.of(new SimpleGrantedAuthority("Human Resource"))
    );
  }

  private Authentication createAdminCSAuthentication() {
    return new TestingAuthenticationToken(
        "admincs",
        "password",
        List.of(new SimpleGrantedAuthority("Admin CS"))
    );
  }

  private Authentication createAddEmployeeAuth() {
    return setUpAdmin();
  }

  private void deleteEmployee(
      String employeeId,
      Authentication authentication
  ) {
    employeeManagementService.deleteEmployees(employeeId, authentication);
  }

  // =========================================================
  // ADD EMPLOYEE
  // =========================================================

  @Test
  @DisplayName("addEmployees - successfully creates new employee")
  void addEmployees_success() {
    AddEmployeeRequest request = createValidRequest("NIK001");

    AddEmployeeResponse response =
        employeeManagementService.addEmployees(request, createAddEmployeeAuth());

    assertThat(response).isNotNull();
    assertThat(response.getNik()).isEqualTo("NIK001");
    assertThat(response.getFullName()).isEqualTo("John Doe");
    assertThat(response.getEmployeeId()).startsWith("BRM");

    Employee saved = employeeRepository.findById(response.getEmployeeId())
        .orElseThrow();

    assertThat(saved.getNik()).isEqualTo("NIK001");
    assertThat(saved.getFullName()).isEqualTo("John Doe");
  }

  @Test
  @DisplayName("addEmployees - throws exception when NIK already exists")
  void addEmployees_duplicateNik_throwsException() {
    employeeManagementService.addEmployees(createValidRequest("NIK001"), createAddEmployeeAuth());

    AddEmployeeRequest duplicateRequest = createValidRequest("NIK001");

    Authentication auth = createAddEmployeeAuth();

    assertThatThrownBy(() -> employeeManagementService.addEmployees(duplicateRequest, auth))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(EmployeeMessage.ALREADY_EXIST.format("NIK001"));
  }


  @Test
  @DisplayName("getAllEmployees - returns all employees")
  void getAllEmployees_success() {
    employeeAccountRepository.deleteAll();
    employeeRepository.deleteAll();

    Authentication adminAuth = createAddEmployeeAuth();

    AddEmployeeResponse first = employeeManagementService.addEmployees(
        createValidRequest("NIK001"), adminAuth
    );

    AddEmployeeResponse second = employeeManagementService.addEmployees(
        createValidRequest("NIK002"), adminAuth
    );

    List<ShowEmployeeResponse> employees =
        employeeManagementService.getAllEmployees();

    assertThat(employees).hasSize(3);

    assertThat(employees)
        .extracting(ShowEmployeeResponse::getEmployeeId)
        .containsExactlyInAnyOrder(
            "BRM1",
            first.getEmployeeId(),
            second.getEmployeeId()
        );
  }


  @Test
  @DisplayName("getAllEmployees - returns empty list when no employees")
  void getAllEmployees_empty() {
    // Clean up any existing employees first
    employeeRepository.deleteAll();
    employeeAccountRepository.deleteAll();

    List<ShowEmployeeResponse> employees =
        employeeManagementService.getAllEmployees();

    assertThat(employees).isEmpty();
  }

  @Test
  @DisplayName("getEmployeeById - returns employee when found")
  void getEmployeeById_success() {
    AddEmployeeResponse created = employeeManagementService.addEmployees(
        createValidRequest("NIK001"), createAddEmployeeAuth()
    );

    GetEmployeeByIdResponse response =
        employeeManagementService.getEmployeeById(
            created.getEmployeeId()
        );

    assertThat(response).isNotNull();
    assertThat(response.getEmployeeId()).isEqualTo(created.getEmployeeId());
    assertThat(response.getNik()).isEqualTo("NIK001");
    assertThat(response.getFullName()).isEqualTo("John Doe");
    assertThat(response.getAddress()).isEqualTo("Jl. Test No. 1");
    assertThat(response.getPhoneNumber()).isEqualTo("081234567890");
    assertThat(response.getPosition()).isEqualTo("TELLER");
  }

  @Test
  @DisplayName("getEmployeeById - throws exception when not found")
  void getEmployeeById_notFound_throwsException() {
    assertThatThrownBy(() ->
        employeeManagementService.getEmployeeById("NONEXISTENT"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining(
            "Employee with ID NONEXISTENT is not found"
        );
  }

  // =========================================================
  // GET EMPLOYEE BY USERNAME
  // =========================================================

  @Test
  @DisplayName("getEmployeeByUsername - returns employee when found")
  void getEmployeeByUsername_success() {
    AddEmployeeResponse created = employeeManagementService.addEmployees(
        createValidRequest("NIK001"), createAddEmployeeAuth()
    );

    createUserAccount(created.getEmployeeId());

    ShowEmployeeResponse response =
        employeeManagementService.getEmployeeByUsername("johndoe");

    assertThat(response).isNotNull();
    assertThat(response.getEmployeeId()).isEqualTo(created.getEmployeeId());
    assertThat(response.getFullName()).isEqualTo("John Doe");
    assertThat(response.getGender()).isEqualTo("MALE");
    assertThat(response.getPosition()).isEqualTo("TELLER");
  }

  @Test
  @DisplayName("getEmployeeByUsername - throws exception when username not found")
  void getEmployeeByUsername_notFound_throwsException() {
    assertThatThrownBy(() ->
        employeeManagementService.getEmployeeByUsername("nonexistent"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining(
            "Employee with the specified username not found"
        );
  }

  // =========================================================
  // UPDATE EMPLOYEE
  // =========================================================

  @Test
  @DisplayName("update - successfully updates employee with Human Resource auth")
  void update_success_withHumanResource() {
    Authentication hrAuth = createHumanResourceAuthentication();

    // Need to create HR account in DB for authentication to work
    createHumanResourceAccount("HR001");

    AddEmployeeResponse created = employeeManagementService.addEmployees(
        createValidRequest("NIK001"), createAddEmployeeAuth()
    );

    AddEmployeeRequest updateRequest = AddEmployeeRequest.builder()
        .nik("NIK001")
        .fullName("John Updated")
        .gender("MALE")
        .placeOfBirth("Bandung")
        .dateOfBirth(LocalDate.of(1990, 5, 15))
        .address("Jl. Updated No. 2")
        .phoneNumber("081234567891")
        .position("MANAGER")
        .bankNames("Bank C")
        .accountNumber("ACC888")
        .npwp("NPWP888")
        .build();

    AddEmployeeResponse updated = employeeManagementService.update(
        created.getEmployeeId(),
        updateRequest,
        hrAuth
    );

    assertThat(updated.getFullName()).isEqualTo("John Updated");
    assertThat(updated.getAddress()).isEqualTo("Jl. Updated No. 2");
    assertThat(updated.getPosition()).isEqualTo("MANAGER");

    Employee saved = employeeRepository.findById(created.getEmployeeId())
        .orElseThrow();

    assertThat(saved.getFullName()).isEqualTo("John Updated");
    assertThat(saved.getPosition()).isEqualTo("MANAGER");
  }

  @Test
  @DisplayName("update - successfully updates employee with Super Admin auth")
  void update_success_withSuperAdmin() {
    Authentication adminAuth = setUpAdmin();

    AddEmployeeResponse created = employeeManagementService.addEmployees(
        createValidRequest("NIK001"), createAddEmployeeAuth()
    );

    AddEmployeeRequest updateRequest = AddEmployeeRequest.builder()
        .nik("NIK001")
        .fullName("John Updated")
        .gender("MALE")
        .placeOfBirth("Bandung")
        .dateOfBirth(LocalDate.of(1990, 5, 15))
        .address("Jl. Updated No. 2")
        .phoneNumber("081234567891")
        .position("MANAGER")
        .bankNames("Bank C")
        .accountNumber("ACC888")
        .npwp("NPWP888")
        .build();

    AddEmployeeResponse updated = employeeManagementService.update(
        created.getEmployeeId(),
        updateRequest,
        adminAuth
    );

    assertThat(updated.getFullName()).isEqualTo("John Updated");
    assertThat(updated.getAddress()).isEqualTo("Jl. Updated No. 2");
    assertThat(updated.getPosition()).isEqualTo("MANAGER");

    Employee saved = employeeRepository.findById(created.getEmployeeId())
        .orElseThrow();

    assertThat(saved.getFullName()).isEqualTo("John Updated");
    assertThat(saved.getPosition()).isEqualTo("MANAGER");
  }

  @Test
  @DisplayName("update - throws exception when employee not found")
  void update_notFound_throwsException() {
    Authentication adminAuth = setUpAdmin();
    AddEmployeeRequest request = createValidRequest("NIK001");

    assertThatThrownBy(() ->
        employeeManagementService.update(
            "NONEXISTENT",
            request,
            adminAuth
        ))
        .isInstanceOf(EntityNotFoundException.class)
        .hasMessageContaining(
            "Employee with ID NONEXISTENT is not found"
        );
  }

  @Test
  @DisplayName("update - throws exception when unauthorized (User role)")
  void update_unauthorized_userRole_throwsException() {
    AddEmployeeResponse created = employeeManagementService.addEmployees(
        createValidRequest("NIK001"), createAddEmployeeAuth()
    );

    String employeeId = created.getEmployeeId();
    AddEmployeeRequest updateRequest = createValidRequest("NIK001");
    Authentication unauthorizedAuth = createUserAuthentication();

    assertThatThrownBy(() ->
        employeeManagementService.update(
            employeeId,
            updateRequest,
            unauthorizedAuth
        ))
        .isInstanceOf(AccessDeniedException.class)
        .hasMessageContaining("You do not have permission to");
  }

  @Test
  @DisplayName("update - throws exception when unauthorized (Admin CS role)")
  void update_unauthorized_adminCSRole_throwsException() {
    AddEmployeeResponse created = employeeManagementService.addEmployees(
        createValidRequest("NIK001"), createAddEmployeeAuth()
    );

    String employeeId = created.getEmployeeId();
    AddEmployeeRequest updateRequest = createValidRequest("NIK001");
    Authentication unauthorizedAuth = createAdminCSAuthentication();

    assertThatThrownBy(() ->
        employeeManagementService.update(
            employeeId,
            updateRequest,
            unauthorizedAuth
        ))
        .isInstanceOf(AccessDeniedException.class)
        .hasMessageContaining("You do not have permission to");
  }

  @Test
  @DisplayName("update - throws exception when unauthorized (Admin Teller role)")
  void update_unauthorized_adminTellerRole_throwsException() {
    AddEmployeeResponse created = employeeManagementService.addEmployees(
        createValidRequest("NIK001"), createAddEmployeeAuth()
    );

    String employeeId = created.getEmployeeId();
    AddEmployeeRequest updateRequest = createValidRequest("NIK001");
    Authentication unauthorizedAuth = new TestingAuthenticationToken(
        "teller",
        "password",
        List.of(new SimpleGrantedAuthority("Admin Teller"))
    );

    assertThatThrownBy(() ->
        employeeManagementService.update(
            employeeId,
            updateRequest,
            unauthorizedAuth
        ))
        .isInstanceOf(AccessDeniedException.class)
        .hasMessageContaining("You do not have permission to");
  }

  // =========================================================
  // DELETE EMPLOYEE
  // =========================================================

  @Test
  @DisplayName("deleteEmployees - successfully deletes employee with Super Admin auth")
  void deleteEmployees_success_withSuperAdmin() {
    Authentication adminAuth = setUpAdmin();

    AddEmployeeResponse created = employeeManagementService.addEmployees(
        createValidRequest("NIK001"), createAddEmployeeAuth()
    );

    createUserAccount(created.getEmployeeId());

    deleteEmployee(created.getEmployeeId(), adminAuth);

    assertThat(employeeRepository.findById(created.getEmployeeId()))
        .isEmpty();

    assertThat(employeeAccountRepository.findById(created.getEmployeeId()))
        .isEmpty();
  }

  @Test
  @DisplayName("deleteEmployees - successfully deletes employee with Human Resource auth")
  void deleteEmployees_success_withHumanResource() {
    Authentication hrAuth = createHumanResourceAuthentication();

    // Need to create HR account in DB for authentication to work
    createHumanResourceAccount("HR001");

    AddEmployeeResponse created = employeeManagementService.addEmployees(
        createValidRequest("NIK001"), createAddEmployeeAuth()
    );

    createUserAccount(created.getEmployeeId());

    deleteEmployee(created.getEmployeeId(), hrAuth);

    assertThat(employeeRepository.findById(created.getEmployeeId()))
        .isEmpty();

    assertThat(employeeAccountRepository.findById(created.getEmployeeId()))
        .isEmpty();
  }

  @Test
  @DisplayName("deleteEmployees - throws exception when employee not found")
  void deleteEmployees_notFound_throwsException() {
    Authentication authentication = createUserAuthentication();

    assertThatThrownBy(() ->
        deleteEmployee("NONEXISTENT", authentication))
        .isInstanceOf(EntityNotFoundException.class)
        .hasMessageContaining(
            "Employee with ID NONEXISTENT is not found"
        );
  }

  @Test
  @DisplayName("deleteEmployees - throws exception when unauthorized (User role)")
  void deleteEmployees_unauthorized_userRole_throwsException() {
    AddEmployeeResponse created = employeeManagementService.addEmployees(
        createValidRequest("NIK001"), createAddEmployeeAuth()
    );

    String employeeId = created.getEmployeeId();

    createUserAccount(employeeId);

    Authentication unauthorizedAuth = createUserAuthentication();

    assertThatThrownBy(() ->
        employeeManagementService.deleteEmployees(
            employeeId,
            unauthorizedAuth
        ))
        .isInstanceOf(AccessDeniedException.class)
        .hasMessageContaining("You do not have permission to");
  }

  @Test
  @DisplayName("deleteEmployees - throws exception when unauthorized (Admin CS role)")
  void deleteEmployees_unauthorized_adminCSRole_throwsException() {
    AddEmployeeResponse created = employeeManagementService.addEmployees(
        createValidRequest("NIK001"), createAddEmployeeAuth()
    );

    String employeeId = created.getEmployeeId();

    createUserAccount(employeeId);

    Authentication unauthorizedAuth = createAdminCSAuthentication();

    assertThatThrownBy(() ->
        employeeManagementService.deleteEmployees(
            employeeId,
            unauthorizedAuth
        ))
        .isInstanceOf(AccessDeniedException.class)
        .hasMessageContaining("You do not have permission to");
  }

  @Test
  @DisplayName("deleteEmployees - throws exception when unauthorized (Admin Teller role)")
  void deleteEmployees_unauthorized_adminTellerRole_throwsException() {
    AddEmployeeResponse created = employeeManagementService.addEmployees(
        createValidRequest("NIK001"), createAddEmployeeAuth()
    );

    String employeeId = created.getEmployeeId();

    createUserAccount(employeeId);

    Authentication unauthorizedAuth = new TestingAuthenticationToken(
        "teller",
        "password",
        List.of(new SimpleGrantedAuthority("Admin Teller"))
    );

    assertThatThrownBy(() ->
        employeeManagementService.deleteEmployees(
            employeeId,
            unauthorizedAuth
        ))
        .isInstanceOf(AccessDeniedException.class)
        .hasMessageContaining("You do not have permission to");
  }
}
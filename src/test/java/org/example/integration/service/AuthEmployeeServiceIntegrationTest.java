package org.example.integration.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import org.example.dto.request.EmployeeAccountRequest;
import org.example.dto.request.RegisterRequest;
import org.example.dto.response.LoginResult;
import org.example.dto.response.RegisterResponse;
import org.example.dto.response.ShowAccountEmployeeResponse;
import org.example.entity.Employee;
import org.example.entity.EmployeeAccount;
import org.example.entity.RoleAccount;
import org.example.enums.AccountMessage;
import org.example.enums.LoginMessage;
import org.example.repository.EmployeeAccountRepository;
import org.example.repository.EmployeeRepository;
import org.example.repository.RoleAccountRepository;
import org.example.service.AuthEmployeeService;
import org.example.service.EmailValidationService;
import org.example.service.JwtService;
import org.example.service.RedisSessionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
class AuthEmployeeServiceIntegrationTest extends AbstractServiceIntegrationTest {

  @Autowired
  private AuthEmployeeService authEmployeeService;

  @Autowired
  private EmployeeAccountRepository employeeAccountRepository;

  @Autowired
  private EmployeeRepository employeeRepository;

  @Autowired
  private RoleAccountRepository roleAccountRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  @MockitoBean
  private JwtService jwtService;

  @MockitoBean
  private RedisSessionService redisSessionService;

  @MockitoBean
  private EmailValidationService emailValidationService;

  private Authentication adminAuth;

  @BeforeEach
  void setUp() {
    RoleAccount adminRole = new RoleAccount();
    adminRole.setRoleId("R01");
    adminRole.setDescription("Super Admin");
    roleAccountRepository.save(adminRole);

    RoleAccount userRole = new RoleAccount();
    userRole.setRoleId("R02");
    userRole.setDescription("User");
    roleAccountRepository.save(userRole);

    Employee adminEmployee = new Employee();
    adminEmployee.setEmployeeId("BRM1");
    adminEmployee.setNik("ADMIN001");
    adminEmployee.setFullName("Admin User");
    adminEmployee.setGender("MALE");
    adminEmployee.setPlaceOfBirth("Jakarta");
    adminEmployee.setDateOfBirth(java.time.LocalDate.of(1980, 1, 1));
    adminEmployee.setAddress("Admin Address");
    adminEmployee.setPhoneNumber("08111111111");
    adminEmployee.setPosition("SUPER_ADMIN");
    adminEmployee.setBankNames("Bank A");
    adminEmployee.setAccountNumber("ACC001");
    adminEmployee.setNpwp("NPWP001");
    employeeRepository.save(adminEmployee);

    EmployeeAccount adminAccount = new EmployeeAccount();
    adminAccount.setEmployeeId("BRM1");
    adminAccount.setUsername("admin");
    adminAccount.setPassword(passwordEncoder.encode("password"));
    adminAccount.setRoleId("R01");
    employeeAccountRepository.save(adminAccount);

    adminAuth = new TestingAuthenticationToken("admin", "password",
        List.of(new SimpleGrantedAuthority("Super Admin")));

    Mockito.when(jwtService.generateToken(Mockito.anyString(), Mockito.anyString()))
        .thenReturn("test-jwt-token");
    Mockito.when(redisSessionService.createSession(Mockito.anyString(), Mockito.anyString()))
        .thenReturn(true);
  }

  private RegisterRequest createValidRegisterRequest(String employeeId, String username) {
    return RegisterRequest.builder()
        .employeeId(employeeId)
        .username(username)
        .password("password123")
        .roleId("R02")
        .build();
  }

  private EmployeeAccountRequest createRoleUpdateRequest() {
    return EmployeeAccountRequest.builder()
        .roleId("R01")
        .build();
  }

  @Test
  @DisplayName("registerEmployeesAccount - successfully registers new employee account")
  void registerEmployeesAccount_success() {
    RegisterRequest request = createValidRegisterRequest("EMP001", "johndoe");

    RegisterResponse response = authEmployeeService.registerEmployeesAccount(request, adminAuth);

    assertThat(response).isNotNull();
    assertThat(response.getEmployeeId()).isEqualTo("EMP001");
    assertThat(response.getUsername()).isEqualTo("johndoe");
    assertThat(response.getRoleId()).isEqualTo("R02");

    EmployeeAccount saved = employeeAccountRepository.findById("EMP001").orElseThrow();
    assertThat(saved.getEmployeeId()).isEqualTo("EMP001");
    assertThat(saved.getUsername()).isEqualTo("johndoe");
    assertThat(passwordEncoder.matches("password123", saved.getPassword())).isTrue();
    assertThat(saved.getRoleId()).isEqualTo("R02");
  }

  @Test
  @DisplayName("registerEmployeesAccount - throws exception when employeeId already exists")
  void registerEmployeesAccount_duplicateEmployeeId_throwsException() {
    RegisterRequest request1 = createValidRegisterRequest("EMP001", "johndoe");
    authEmployeeService.registerEmployeesAccount(request1, adminAuth);

    RegisterRequest request2 = createValidRegisterRequest("EMP001", "janedoe");

    assertThatThrownBy(() -> authEmployeeService.registerEmployeesAccount(request2, adminAuth))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(AccountMessage.EMPLOYEE_ALREADY_HAS_ACCOUNT.format("EMP001"));
  }

  @Test
  @DisplayName("registerEmployeesAccount - throws exception when username already exists")
  void registerEmployeesAccount_duplicateUsername_throwsException() {
    RegisterRequest request1 = createValidRegisterRequest("EMP001", "johndoe");
    authEmployeeService.registerEmployeesAccount(request1, adminAuth);

    RegisterRequest request2 = createValidRegisterRequest("EMP002", "johndoe");

    assertThatThrownBy(() -> authEmployeeService.registerEmployeesAccount(request2, adminAuth))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(AccountMessage.USERNAME_ALREADY_EXISTS.format("johndoe"));
  }

  @Test
  @DisplayName("registerEmployeesAccount - throws exception when unauthorized")
  void registerEmployeesAccount_unauthorized_throwsException() {
    RegisterRequest request = createValidRegisterRequest("EMP001", "johndoe");
    Authentication unauthorizedAuth = new TestingAuthenticationToken("user", "password",
        List.of(new SimpleGrantedAuthority("User")));

    assertThatThrownBy(() -> authEmployeeService.registerEmployeesAccount(request, unauthorizedAuth))
        .isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
  }

  @Test
  @DisplayName("adminLogin - successfully authenticates and returns token")
  void adminLogin_success() {
    EmployeeAccount account = new EmployeeAccount();
    account.setEmployeeId("EMP001");
    account.setUsername("johndoe");
    account.setPassword(passwordEncoder.encode("password123"));
    account.setRoleId("R02");
    employeeAccountRepository.save(account);

    Mockito.when(redisSessionService.hasActiveSession("johndoe")).thenReturn(false);
    Mockito.when(redisSessionService.createSession(Mockito.anyString(), Mockito.anyString()))
        .thenReturn(true);

    LoginResult response = authEmployeeService.adminLogin("johndoe", "password123");

    assertThat(response).isNotNull();
    assertThat(response.getToken()).isEqualTo("test-jwt-token");
    assertThat(response.getUsername()).isEqualTo("johndoe");

    Mockito.verify(redisSessionService).createSession(Mockito.eq("johndoe"), Mockito.anyString());
    Mockito.verify(jwtService).generateToken(Mockito.eq("johndoe"), Mockito.anyString());
  }

  @Test
  @DisplayName("adminLogin - throws exception for invalid username")
  void adminLogin_invalidUsername_throwsException() {
    Mockito.when(redisSessionService.hasActiveSession("nonexistent")).thenReturn(false);
    assertThatThrownBy(() -> authEmployeeService.adminLogin("nonexistent", "password123"))
        .isInstanceOf(BadCredentialsException.class)
        .hasMessageContaining(LoginMessage.ACCOUNT_NOTFOUND.getDesc());
  }

  @Test
  @DisplayName("adminLogin - throws exception for invalid password")
  void adminLogin_invalidPassword_throwsException() {
    EmployeeAccount account = new EmployeeAccount();
    account.setEmployeeId("EMP001");
    account.setUsername("johndoe");
    account.setPassword(passwordEncoder.encode("password123"));
    account.setRoleId("R02");
    employeeAccountRepository.save(account);

    Mockito.when(redisSessionService.hasActiveSession("johndoe")).thenReturn(false);
    assertThatThrownBy(() -> authEmployeeService.adminLogin("johndoe", "wrongpassword"))
        .isInstanceOf(BadCredentialsException.class)
        .hasMessageContaining(LoginMessage.WRONGPASSWORD.getDesc());
  }

  @Test
  @DisplayName("adminLogin - throws exception when account already has active session")
  void adminLogin_accountInUse_throwsException() {
    EmployeeAccount account = new EmployeeAccount();
    account.setEmployeeId("EMP001");
    account.setUsername("johndoe");
    account.setPassword(passwordEncoder.encode("password123"));
    account.setRoleId("R02");
    employeeAccountRepository.save(account);

    Mockito.when(redisSessionService.createSession(Mockito.anyString(), Mockito.anyString()))
        .thenReturn(false);

    assertThatThrownBy(() -> authEmployeeService.adminLogin("johndoe", "password123"))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(LoginMessage.SESSIONACTIVE.getDesc());
  }

  @Test
  @DisplayName("showAccounts - returns all employee accounts with joined data")
  void showAccounts_success() {
    Employee emp1 = new Employee();
    emp1.setEmployeeId("EMP001");
    emp1.setNik("NIK001");
    emp1.setFullName("John Doe");
    emp1.setGender("MALE");
    emp1.setPlaceOfBirth("Jakarta");
    emp1.setDateOfBirth(java.time.LocalDate.of(1990, 1, 1));
    emp1.setAddress("Address 1");
    emp1.setPhoneNumber("08111111111");
    emp1.setPosition("MANAGER");
    emp1.setBankNames("Bank A");
    emp1.setAccountNumber("ACC001");
    emp1.setNpwp("NPWP001");
    employeeRepository.save(emp1);

    Employee emp2 = new Employee();
    emp2.setEmployeeId("EMP002");
    emp2.setNik("NIK002");
    emp2.setFullName("Jane Smith");
    emp2.setGender("FEMALE");
    emp2.setPlaceOfBirth("Bandung");
    emp2.setDateOfBirth(java.time.LocalDate.of(1992, 2, 2));
    emp2.setAddress("Address 2");
    emp2.setPhoneNumber("08122222222");
    emp2.setPosition("TELLER");
    emp2.setBankNames("Bank B");
    emp2.setAccountNumber("ACC002");
    emp2.setNpwp("NPWP002");
    employeeRepository.save(emp2);

    EmployeeAccount acc1 = new EmployeeAccount();
    acc1.setEmployeeId("EMP001");
    acc1.setUsername("johndoe");
    acc1.setPassword(passwordEncoder.encode("password123"));
    acc1.setRoleId("R01");
    employeeAccountRepository.save(acc1);

    EmployeeAccount acc2 = new EmployeeAccount();
    acc2.setEmployeeId("EMP002");
    acc2.setUsername("janesmith");
    acc2.setPassword(passwordEncoder.encode("password123"));
    acc2.setRoleId("R02");
    employeeAccountRepository.save(acc2);

    List<ShowAccountEmployeeResponse> accounts = authEmployeeService.showAccounts();

    // Includes admin account from @BeforeEach
    assertThat(accounts).hasSize(3);
    assertThat(accounts).extracting(ShowAccountEmployeeResponse::getUsername)
        .containsExactlyInAnyOrder("admin", "johndoe", "janesmith");
    assertThat(accounts).extracting(ShowAccountEmployeeResponse::getDescription)
        .containsExactlyInAnyOrder("Super Admin", "Super Admin", "User");
  }

  @Test
  @DisplayName("showAccounts - returns admin account when only admin exists")
  void showAccounts_adminOnly() {
    List<ShowAccountEmployeeResponse> accounts = authEmployeeService.showAccounts();
    assertThat(accounts).hasSize(1);
    assertThat(accounts.getFirst().getUsername()).isEqualTo("admin");
    assertThat(accounts.getFirst().getDescription()).isEqualTo("Super Admin");
  }

  @Test
  @DisplayName("getAccountById - returns account when found")
  void getAccountById_success() {
    Employee emp = new Employee();
    emp.setEmployeeId("EMP001");
    emp.setNik("NIK001");
    emp.setFullName("John Doe");
    emp.setGender("MALE");
    emp.setPlaceOfBirth("Jakarta");
    emp.setDateOfBirth(java.time.LocalDate.of(1990, 1, 1));
    emp.setAddress("Address 1");
    emp.setPhoneNumber("08111111111");
    emp.setPosition("MANAGER");
    emp.setBankNames("Bank A");
    emp.setAccountNumber("ACC001");
    emp.setNpwp("NPWP001");
    employeeRepository.save(emp);

    EmployeeAccount account = new EmployeeAccount();
    account.setEmployeeId("EMP001");
    account.setUsername("johndoe");
    account.setPassword(passwordEncoder.encode("password123"));
    account.setRoleId("R01");
    employeeAccountRepository.save(account);

    EmployeeAccount response = authEmployeeService.getAccountById("EMP001");

    assertThat(response).isNotNull();
    assertThat(response.getEmployeeId()).isEqualTo("EMP001");
    assertThat(response.getUsername()).isEqualTo("johndoe");
    assertThat(response.getRoleId()).isEqualTo("R01");
  }

  @Test
  @DisplayName("getAccountById - throws exception when not found")
  void getAccountById_notFound_throwsException() {
    assertThatThrownBy(() -> authEmployeeService.getAccountById("NONEXISTENT"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining(LoginMessage.ACCOUNTWITHEMPLOYEEID_NOT_FOUND.format("NONEXISTENT"));
  }

  @Test
  @DisplayName("updateRole - successfully updates role with valid auth")
  void updateRole_success() {
    Employee emp = new Employee();
    emp.setEmployeeId("EMP001");
    emp.setNik("NIK001");
    emp.setFullName("John Doe");
    emp.setGender("MALE");
    emp.setPlaceOfBirth("Jakarta");
    emp.setDateOfBirth(java.time.LocalDate.of(1990, 1, 1));
    emp.setAddress("Address 1");
    emp.setPhoneNumber("08111111111");
    emp.setPosition("MANAGER");
    emp.setBankNames("Bank A");
    emp.setAccountNumber("ACC001");
    emp.setNpwp("NPWP001");
    employeeRepository.save(emp);

    EmployeeAccount account = new EmployeeAccount();
    account.setEmployeeId("EMP001");
    account.setUsername("johndoe");
    account.setPassword(passwordEncoder.encode("password123"));
    account.setRoleId("R02");
    employeeAccountRepository.save(account);

    EmployeeAccountRequest request = createRoleUpdateRequest();

    EmployeeAccount response = authEmployeeService.updateRole("EMP001", request, adminAuth);

    assertThat(response).isNotNull();
    assertThat(response.getRoleId()).isEqualTo("R01");

    EmployeeAccount updated = employeeAccountRepository.findById("EMP001").orElseThrow();
    assertThat(updated.getRoleId()).isEqualTo("R01");
  }

  @Test
  @DisplayName("updateRole - throws exception when account not found")
  void updateRole_notFound_throwsException() {
    EmployeeAccountRequest request = createRoleUpdateRequest();

    assertThatThrownBy(() -> authEmployeeService.updateRole("NONEXISTENT", request, adminAuth))
        .isInstanceOf(EntityNotFoundException.class)
        .hasMessageContaining(LoginMessage.ACCOUNTWITHEMPLOYEEID_NOT_FOUND.format("NONEXISTENT"));
  }

  @Test
  @DisplayName("updateRole - throws exception when unauthorized")
  void updateRole_unauthorized_throwsException() {
    Employee emp = new Employee();
    emp.setEmployeeId("EMP001");
    emp.setNik("NIK001");
    emp.setFullName("John Doe");
    emp.setGender("MALE");
    emp.setPlaceOfBirth("Jakarta");
    emp.setDateOfBirth(java.time.LocalDate.of(1990, 1, 1));
    emp.setAddress("Address 1");
    emp.setPhoneNumber("08111111111");
    emp.setPosition("MANAGER");
    emp.setBankNames("Bank A");
    emp.setAccountNumber("ACC001");
    emp.setNpwp("NPWP001");
    employeeRepository.save(emp);

    EmployeeAccount account = new EmployeeAccount();
    account.setEmployeeId("EMP001");
    account.setUsername("johndoe");
    account.setPassword(passwordEncoder.encode("password123"));
    account.setRoleId("R02");
    employeeAccountRepository.save(account);

    EmployeeAccountRequest request = createRoleUpdateRequest();

    Authentication unauthorizedAuth = new TestingAuthenticationToken("user", "password",
        List.of(new SimpleGrantedAuthority("User")));

    assertThatThrownBy(() -> authEmployeeService.updateRole("EMP001", request, unauthorizedAuth))
        .isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
  }

  @Test
  @DisplayName("updateRole - throws exception when account in use")
  void updateRole_accountInUse_throwsException() {
    Employee emp = new Employee();
    emp.setEmployeeId("EMP001");
    emp.setNik("NIK001");
    emp.setFullName("John Doe");
    emp.setGender("MALE");
    emp.setPlaceOfBirth("Jakarta");
    emp.setDateOfBirth(java.time.LocalDate.of(1990, 1, 1));
    emp.setAddress("Address 1");
    emp.setPhoneNumber("08111111111");
    emp.setPosition("MANAGER");
    emp.setBankNames("Bank A");
    emp.setAccountNumber("ACC001");
    emp.setNpwp("NPWP001");
    employeeRepository.save(emp);

    EmployeeAccount account = new EmployeeAccount();
    account.setEmployeeId("EMP001");
    account.setUsername("johndoe");
    account.setPassword(passwordEncoder.encode("password123"));
    account.setRoleId("R02");
    employeeAccountRepository.save(account);

    EmployeeAccountRequest request = createRoleUpdateRequest();

    Mockito.when(redisSessionService.hasActiveSession("johndoe")).thenReturn(true);

    assertThatThrownBy(() -> authEmployeeService.updateRole("EMP001", request, adminAuth))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Cannot modify account because it's currently in use");
  }

  @Test
  @DisplayName("deleteAccount - successfully deletes account with valid auth")
  void deleteAccount_success() {
    Employee emp = new Employee();
    emp.setEmployeeId("EMP001");
    emp.setNik("NIK001");
    emp.setFullName("John Doe");
    emp.setGender("MALE");
    emp.setPlaceOfBirth("Jakarta");
    emp.setDateOfBirth(java.time.LocalDate.of(1990, 1, 1));
    emp.setAddress("Address 1");
    emp.setPhoneNumber("08111111111");
    emp.setPosition("MANAGER");
    emp.setBankNames("Bank A");
    emp.setAccountNumber("ACC001");
    emp.setNpwp("NPWP001");
    employeeRepository.save(emp);

    EmployeeAccount account = new EmployeeAccount();
    account.setEmployeeId("EMP001");
    account.setUsername("johndoe");
    account.setPassword(passwordEncoder.encode("password123"));
    account.setRoleId("R02");
    employeeAccountRepository.save(account);

    authEmployeeService.deleteAccount("EMP001", adminAuth);

    assertThat(employeeAccountRepository.findById("EMP001")).isEmpty();
  }

  @Test
  @DisplayName("deleteAccount - throws exception when account not found")
  void deleteAccount_notFound_throwsException() {
    assertThatThrownBy(() -> authEmployeeService.deleteAccount("NONEXISTENT", adminAuth))
        .isInstanceOf(EntityNotFoundException.class)
        .hasMessageContaining(LoginMessage.ACCOUNTWITHEMPLOYEEID_NOT_FOUND.format("NONEXISTENT"));
  }

  @Test
  @DisplayName("deleteAccount - throws exception when unauthorized")
  void deleteAccount_unauthorized_throwsException() {
    Employee emp = new Employee();
    emp.setEmployeeId("EMP001");
    emp.setNik("NIK001");
    emp.setFullName("John Doe");
    emp.setGender("MALE");
    emp.setPlaceOfBirth("Jakarta");
    emp.setDateOfBirth(java.time.LocalDate.of(1990, 1, 1));
    emp.setAddress("Address 1");
    emp.setPhoneNumber("08111111111");
    emp.setPosition("MANAGER");
    emp.setBankNames("Bank A");
    emp.setAccountNumber("ACC001");
    emp.setNpwp("NPWP001");
    employeeRepository.save(emp);

    EmployeeAccount account = new EmployeeAccount();
    account.setEmployeeId("EMP001");
    account.setUsername("johndoe");
    account.setPassword(passwordEncoder.encode("password123"));
    account.setRoleId("R02");
    employeeAccountRepository.save(account);

    Authentication unauthorizedAuth = new TestingAuthenticationToken("user", "password",
        List.of(new SimpleGrantedAuthority("User")));

    assertThatThrownBy(() -> authEmployeeService.deleteAccount("EMP001", unauthorizedAuth))
        .isInstanceOf(org.springframework.security.access.AccessDeniedException.class);
  }

  @Test
  @DisplayName("deleteAccount - throws exception when account in use")
  void deleteAccount_accountInUse_throwsException() {
    Employee emp = new Employee();
    emp.setEmployeeId("EMP001");
    emp.setNik("NIK001");
    emp.setFullName("John Doe");
    emp.setGender("MALE");
    emp.setPlaceOfBirth("Jakarta");
    emp.setDateOfBirth(java.time.LocalDate.of(1990, 1, 1));
    emp.setAddress("Address 1");
    emp.setPhoneNumber("08111111111");
    emp.setPosition("MANAGER");
    emp.setBankNames("Bank A");
    emp.setAccountNumber("ACC001");
    emp.setNpwp("NPWP001");
    employeeRepository.save(emp);

    EmployeeAccount account = new EmployeeAccount();
    account.setEmployeeId("EMP001");
    account.setUsername("johndoe");
    account.setPassword(passwordEncoder.encode("password123"));
    account.setRoleId("R02");
    employeeAccountRepository.save(account);

    Mockito.when(redisSessionService.hasActiveSession("johndoe")).thenReturn(true);

    assertThatThrownBy(() -> authEmployeeService.deleteAccount("EMP001", adminAuth))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("Cannot delete account because it's currently in use");
  }

  @Test
  @DisplayName("adminLogout - successfully deletes session")
  void adminLogout_success() {
    Mockito.doNothing().when(redisSessionService).deleteSession("johndoe");

    authEmployeeService.adminLogout("johndoe");

    Mockito.verify(redisSessionService).deleteSession("johndoe");
  }
}
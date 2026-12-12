
package org.example.integration.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.example.dto.request.CashWithdrawalAtmRequest;
import org.example.dto.request.CashWithdrawalTellerRequest;
import org.example.dto.response.TransactionResponse;
import org.example.entity.BankAccount;
import org.example.entity.Employee;
import org.example.entity.EmployeeAccount;
import org.example.entity.IdempotencyRecord;
import org.example.entity.RoleAccount;
import org.example.enums.CashWithdrawalMethod;
import org.example.enums.IdempotencyStatus;
import org.example.enums.TransactionStatus;
import org.example.enums.TransactionType;
import org.example.exception.IdempotencyConflictException;
import org.example.repository.BankAccountRepository;
import org.example.repository.CashWithdrawalAtmRepository;
import org.example.repository.CashWithdrawalTellerRepository;
import org.example.repository.EmployeeAccountRepository;
import org.example.repository.EmployeeRepository;
import org.example.repository.IdempotencyRepository;
import org.example.repository.RoleAccountRepository;
import org.example.repository.TransactionHistoryRepository;
import org.example.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
@Transactional
class TransactionServiceIdempotencyIntegrationTest
    extends AbstractServiceIntegrationTest {

  private static final String TEST_ACCOUNT = "ACC-TEST-001";
  private static final String TELLER_USERNAME = "teller1";
  private static final String TELLER_EMPLOYEE_ID = "BRM1";
  private static final String IDEMPOTENCY_KEY = "idem-test-001";

  @Autowired
  private TransactionService transactionService;

  @Autowired
  private BankAccountRepository bankAccountRepository;

  @Autowired
  private TransactionHistoryRepository transactionHistoryRepository;

  @Autowired
  private CashWithdrawalAtmRepository cashWithdrawalAtmRepository;

  @Autowired
  private CashWithdrawalTellerRepository cashWithdrawalTellerRepository;

  @Autowired
  private IdempotencyRepository idempotencyRepository;

  @Autowired
  private EmployeeRepository employeeRepository;

  @Autowired
  private EmployeeAccountRepository employeeAccountRepository;

  @Autowired
  private RoleAccountRepository roleAccountRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  private Authentication authentication;

  @BeforeEach
  void setUp() {
    cashWithdrawalAtmRepository.deleteAll();
    cashWithdrawalTellerRepository.deleteAll();
    transactionHistoryRepository.deleteAll();
    idempotencyRepository.deleteAll();
    bankAccountRepository.deleteAll();
    employeeAccountRepository.deleteAll();
    employeeRepository.deleteAll();
    roleAccountRepository.deleteAll();

    RoleAccount tellerRole = new RoleAccount();
    tellerRole.setRoleId("R03");
    tellerRole.setDescription("Admin Teller");
    roleAccountRepository.save(tellerRole);

    Employee tellerEmployee = new Employee();
    tellerEmployee.setEmployeeId(TELLER_EMPLOYEE_ID);
    tellerEmployee.setNik("TELLER001");
    tellerEmployee.setFullName("Test Teller");
    tellerEmployee.setGender("MALE");
    tellerEmployee.setPlaceOfBirth("Jakarta");
    tellerEmployee.setDateOfBirth(LocalDate.of(1990, 1, 1));
    tellerEmployee.setAddress("Teller Address");
    tellerEmployee.setPhoneNumber("08123456789");
    tellerEmployee.setPosition("TELLER");
    tellerEmployee.setBankNames("Test Bank");
    tellerEmployee.setAccountNumber("ACC001");
    tellerEmployee.setNpwp("NPWP001");
    employeeRepository.save(tellerEmployee);

    EmployeeAccount tellerAccount = new EmployeeAccount();
    tellerAccount.setEmployeeId(TELLER_EMPLOYEE_ID);
    tellerAccount.setUsername(TELLER_USERNAME);
    tellerAccount.setPassword(passwordEncoder.encode("password"));
    tellerAccount.setRoleId("R03");
    employeeAccountRepository.save(tellerAccount);

    BankAccount account = new BankAccount();
    account.setAccountNumber(TEST_ACCOUNT);
    account.setBalance(new BigDecimal("1000000.00"));
    account.setAccountType("SAVINGS");
    bankAccountRepository.save(account);

    authentication = new TestingAuthenticationToken(
        TELLER_USERNAME,
        "password",
        List.of(new SimpleGrantedAuthority("Admin Teller"))
    );
  }

  private CashWithdrawalAtmRequest createAtmRequest() {
    return CashWithdrawalAtmRequest.builder()
        .transactionId("dummy")
        .atmId("ATM001")
        .terminalId("TERM001")
        .referenceNumber("REF001")
        .dispenseStatus("SUCCESS")
        .build();
  }

  private CashWithdrawalTellerRequest createTellerRequest() {
    return CashWithdrawalTellerRequest.builder()
        .transactionId("dummy")
        .withdrawerIdentityNumber("ID001")
        .withdrawerName("John Doe")
        .withdrawalSlipNumber("WS001")
        .branchName("Main Branch")
        .tellerId(TELLER_USERNAME)
        .build();
  }

  private BankAccount getTestAccount() {
    return bankAccountRepository.findById(TEST_ACCOUNT).orElseThrow();
  }

  @Test
  @DisplayName("First-time ATM withdrawal with new idempotency key succeeds")
  void atmWithdrawal_firstRequest_succeeds() {
    BigDecimal amount = new BigDecimal("100000.00");

    TransactionResponse response = transactionService.cashWithdrawal(
        IDEMPOTENCY_KEY,
        TEST_ACCOUNT,
        amount,
        CashWithdrawalMethod.ATM,
        createAtmRequest(),
        null,
        authentication
    );

    assertThat(response).isNotNull();
    assertThat(response.getTransactionId()).isNotNull();
    assertThat(response.getAmount()).isEqualByComparingTo(amount);
    assertThat(response.getTransactionType())
        .isEqualToIgnoringCase(TransactionType.CASH_WITHDRAWAL.getDesc());
    assertThat(response.getStatus())
        .isEqualToIgnoringCase(TransactionStatus.SUCCESS.getDesc());

    assertThat(getTestAccount().getBalance())
        .isEqualByComparingTo("900000.00");

    assertThat(transactionHistoryRepository.count()).isEqualTo(1);
    assertThat(cashWithdrawalAtmRepository.count()).isEqualTo(1);

    Optional<IdempotencyRecord> idemRecord =
        idempotencyRepository.findByOwnerIdentifierAndOperationTypeAndIdempotencyKey(
            TELLER_EMPLOYEE_ID,
            "CASH_WITHDRAWAL",
            IDEMPOTENCY_KEY
        );

    assertThat(idemRecord).isPresent();
    assertThat(idemRecord.get().getStatus())
        .isEqualTo(IdempotencyStatus.COMPLETED);
    assertThat(idemRecord.get().getResponseBody()).isNotNull();
  }

  @Test
  @DisplayName("Repeat ATM withdrawal with same key returns cached response")
  void atmWithdrawal_repeatRequest_returnsCachedResponse() {
    BigDecimal amount = new BigDecimal("100000.00");
    CashWithdrawalAtmRequest request = createAtmRequest();

    TransactionResponse firstResponse = transactionService.cashWithdrawal(
        IDEMPOTENCY_KEY, TEST_ACCOUNT, amount,
        CashWithdrawalMethod.ATM, request, null, authentication
    );

    TransactionResponse secondResponse = transactionService.cashWithdrawal(
        IDEMPOTENCY_KEY, TEST_ACCOUNT, amount,
        CashWithdrawalMethod.ATM, request, null, authentication
    );

    assertThat(secondResponse.getTransactionId())
        .isEqualTo(firstResponse.getTransactionId());
    assertThat(secondResponse.getAmount())
        .isEqualByComparingTo(firstResponse.getAmount());
    assertThat(secondResponse.getCreatedAt())
        .isEqualTo(firstResponse.getCreatedAt());

    assertThat(getTestAccount().getBalance())
        .isEqualByComparingTo("900000.00");
    assertThat(transactionHistoryRepository.count()).isEqualTo(1);
    assertThat(cashWithdrawalAtmRepository.count()).isEqualTo(1);
  }

  @Test
  @DisplayName("Same idempotency key with different amount throws conflict")
  void atmWithdrawal_differentAmount_throwsConflict() {
    CashWithdrawalAtmRequest request = createAtmRequest();
    BigDecimal firstAmount = new BigDecimal("100000.00");
    BigDecimal differentAmount = new BigDecimal("200000.00");

    transactionService.cashWithdrawal(
        IDEMPOTENCY_KEY,
        TEST_ACCOUNT,
        firstAmount,
        CashWithdrawalMethod.ATM,
        request,
        null,
        authentication
    );

    assertThatThrownBy(() -> transactionService.cashWithdrawal(
        IDEMPOTENCY_KEY,
        TEST_ACCOUNT,
        differentAmount,
        CashWithdrawalMethod.ATM,
        request,
        null,
        authentication
    ))
        .isInstanceOf(IdempotencyConflictException.class)
        .hasMessageContaining("different request payload");
  }

  @Test
  @DisplayName("First-time Teller withdrawal with new idempotency key succeeds")
  void tellerWithdrawal_firstRequest_succeeds() {
    BigDecimal amount = new BigDecimal("100000.00");

    TransactionResponse response = transactionService.cashWithdrawal(
        IDEMPOTENCY_KEY,
        TEST_ACCOUNT,
        amount,
        CashWithdrawalMethod.TELLER,
        null,
        createTellerRequest(),
        authentication
    );

    assertThat(response).isNotNull();
    assertThat(response.getTransactionId()).isNotNull();
    assertThat(response.getAmount()).isEqualByComparingTo(amount);
    assertThat(response.getTransactionType())
        .isEqualToIgnoringCase(TransactionType.CASH_WITHDRAWAL.getDesc());
    assertThat(response.getStatus())
        .isEqualToIgnoringCase(TransactionStatus.SUCCESS.getDesc());

    assertThat(getTestAccount().getBalance())
        .isEqualByComparingTo("900000.00");

    assertThat(transactionHistoryRepository.count()).isEqualTo(1);
    assertThat(cashWithdrawalTellerRepository.count()).isEqualTo(1);

    Optional<IdempotencyRecord> idemRecord =
        idempotencyRepository.findByOwnerIdentifierAndOperationTypeAndIdempotencyKey(
            TELLER_EMPLOYEE_ID,
            "CASH_WITHDRAWAL",
            IDEMPOTENCY_KEY
        );

    assertThat(idemRecord).isPresent();
    assertThat(idemRecord.get().getStatus())
        .isEqualTo(IdempotencyStatus.COMPLETED);
  }

  @Test
  @DisplayName("Repeat Teller withdrawal with same key returns cached response")
  void tellerWithdrawal_repeatRequest_returnsCachedResponse() {
    BigDecimal amount = new BigDecimal("100000.00");
    CashWithdrawalTellerRequest request = createTellerRequest();

    TransactionResponse firstResponse = transactionService.cashWithdrawal(
        IDEMPOTENCY_KEY, TEST_ACCOUNT, amount,
        CashWithdrawalMethod.TELLER, null, request, authentication
    );

    TransactionResponse secondResponse = transactionService.cashWithdrawal(
        IDEMPOTENCY_KEY, TEST_ACCOUNT, amount,
        CashWithdrawalMethod.TELLER, null, request, authentication
    );

    assertThat(secondResponse.getTransactionId())
        .isEqualTo(firstResponse.getTransactionId());
    assertThat(secondResponse.getAmount())
        .isEqualByComparingTo(firstResponse.getAmount());

    assertThat(getTestAccount().getBalance())
        .isEqualByComparingTo("900000.00");
    assertThat(transactionHistoryRepository.count()).isEqualTo(1);
    assertThat(cashWithdrawalTellerRepository.count()).isEqualTo(1);
  }

  @Test
  @DisplayName("Null idempotency key throws IllegalArgumentException")
  void atmWithdrawal_nullIdempotencyKey_throwsException() {
    CashWithdrawalAtmRequest request = createAtmRequest();
    BigDecimal amount = new BigDecimal("100000.00");

    assertThatThrownBy(() -> transactionService.cashWithdrawal(
        null,
        TEST_ACCOUNT,
        amount,
        CashWithdrawalMethod.ATM,
        request,
        null,
        authentication
    ))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Idempotency key is required");
  }

  @Test
  @DisplayName("Blank idempotency key throws IllegalArgumentException")
  void atmWithdrawal_blankIdempotencyKey_throwsException() {
    CashWithdrawalAtmRequest request = createAtmRequest();
    BigDecimal amount = new BigDecimal("100000.00");

    assertThatThrownBy(() -> transactionService.cashWithdrawal(
        "   ",
        TEST_ACCOUNT,
        amount,
        CashWithdrawalMethod.ATM,
        request,
        null,
        authentication
    ))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Idempotency key is required");
  }

  @Test
  @DisplayName("Idempotency key exceeding max length throws IllegalArgumentException")
  void atmWithdrawal_longIdempotencyKey_throwsException() {
    CashWithdrawalAtmRequest request = createAtmRequest();
    BigDecimal amount = new BigDecimal("100000.00");
    String longIdempotencyKey = "a".repeat(101);

    assertThatThrownBy(() -> transactionService.cashWithdrawal(
        longIdempotencyKey,
        TEST_ACCOUNT,
        amount,
        CashWithdrawalMethod.ATM,
        request,
        null,
        authentication
    ))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("exceeds maximum length");
  }

  @Test
  @DisplayName("ATM and Teller withdrawals with different keys are independent")
  void atmAndTeller_withdrawalsWithDifferentKeys_areIndependent() {
    BigDecimal amount = new BigDecimal("100000.00");

    TransactionResponse atmResponse = transactionService.cashWithdrawal(
        "idem-atm-001",
        TEST_ACCOUNT,
        amount,
        CashWithdrawalMethod.ATM,
        createAtmRequest(),
        null,
        authentication
    );

    TransactionResponse tellerResponse = transactionService.cashWithdrawal(
        "idem-teller-001",
        TEST_ACCOUNT,
        amount,
        CashWithdrawalMethod.TELLER,
        null,
        createTellerRequest(),
        authentication
    );

    assertThat(atmResponse).isNotNull();
    assertThat(tellerResponse).isNotNull();
    assertThat(atmResponse.getTransactionId())
        .isNotEqualTo(tellerResponse.getTransactionId());

    assertThat(getTestAccount().getBalance())
        .isEqualByComparingTo("800000.00");

    assertThat(transactionHistoryRepository.count()).isEqualTo(2);
    assertThat(cashWithdrawalAtmRepository.count()).isEqualTo(1);
    assertThat(cashWithdrawalTellerRepository.count()).isEqualTo(1);
  }
}
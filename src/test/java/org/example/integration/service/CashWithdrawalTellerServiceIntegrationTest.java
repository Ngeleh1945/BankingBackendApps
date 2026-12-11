package org.example.integration.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.example.dto.request.CashWithdrawalTellerRequest;
import org.example.dto.response.CashWithdrawalTellerResponse;
import org.example.entity.CashWithdrawalAtm;
import org.example.entity.CashWithdrawalTeller;
import org.example.entity.TransactionHistory;
import org.example.enums.CashWithdrawalTellerMessage;
import org.example.enums.TransactionStatus;
import org.example.enums.TransactionType;
import org.example.repository.CashWithdrawalAtmRepository;
import org.example.repository.CashWithdrawalTellerRepository;
import org.example.repository.TransactionHistoryRepository;
import org.example.service.CashWithdrawalTellerService;
import org.example.util.implementation.AuthenticationUtilImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Testcontainers
class CashWithdrawalTellerServiceIntegrationTest extends AbstractServiceIntegrationTest {

  private static final String TRANSACTION_ID = "TXN-TELLER-001";
  private static final String TRANSFER_TRANSACTION_ID = "TXN-TRANSFER-001";
  private static final String TELLER_ID = "TELLER001";

  @Autowired
  private CashWithdrawalTellerService cashWithdrawalTellerService;

  @Autowired
  private CashWithdrawalTellerRepository cashWithdrawalTellerRepository;

  @Autowired
  private CashWithdrawalAtmRepository cashWithdrawalAtmRepository;

  @Autowired
  private TransactionHistoryRepository transactionHistoryRepository;

  @MockitoBean
  private AuthenticationUtilImpl authenticationUtil;

  @BeforeEach
  void setUp() {
    cashWithdrawalTellerRepository.deleteAll();
    cashWithdrawalAtmRepository.deleteAll();
    transactionHistoryRepository.deleteAll();

    Mockito
        .when(authenticationUtil.getAuthenticatedEmployeeId(Mockito.any(Authentication.class)))
        .thenAnswer(invocation -> {
          Authentication auth = invocation.getArgument(0);
          return auth.getName();
        });
  }

  private TransactionHistory createCashWithdrawalTransaction() {
    TransactionHistory transaction = new TransactionHistory();
    transaction.setTransactionId(TRANSACTION_ID);
    transaction.setSenderAccountNumber("ACC001");
    transaction.setSenderBank("BANK A");
    transaction.setReceiverAccountNumber("CASH");
    transaction.setReceiverBank("-");
    transaction.setAmount(new BigDecimal("100000.00"));
    transaction.setTransactionType(TransactionType.CASH_WITHDRAWAL.getDesc());
    transaction.setStatus(TransactionStatus.SUCCESS.getDesc());
    transaction.setCreatedAt(Instant.now());
    return transactionHistoryRepository.save(transaction);
  }

  private void createTransferTransaction() {
    TransactionHistory transaction = new TransactionHistory();
    transaction.setTransactionId(TRANSFER_TRANSACTION_ID);
    transaction.setSenderAccountNumber("ACC001");
    transaction.setSenderBank("BANK A");
    transaction.setReceiverAccountNumber("ACC002");
    transaction.setReceiverBank("BANK A");
    transaction.setAmount(new BigDecimal("100000.00"));
    transaction.setTransactionType(TransactionType.TRANSFER_SESAMA.getDesc());
    transaction.setStatus(TransactionStatus.SUCCESS.getDesc());
    transaction.setCreatedAt(Instant.now());
    transactionHistoryRepository.save(transaction);
  }

  private CashWithdrawalTellerRequest createValidTellerRequest(String transactionId,
                                                               String tellerId) {
    return CashWithdrawalTellerRequest
        .builder()
        .transactionId(transactionId)
        .withdrawerIdentityNumber("ID001")
        .withdrawerName("John Doe")
        .withdrawalSlipNumber("WS001")
        .branchName("Main Branch")
        .tellerId(tellerId)
        .build();
  }

  private Authentication createTellerAuth() {
    return new TestingAuthenticationToken(TELLER_ID, "password",
        List.of(new SimpleGrantedAuthority("TELLER")));
  }

  private CashWithdrawalTellerResponse createSavedTellerWithdrawal() {
    createCashWithdrawalTransaction();
    return cashWithdrawalTellerService.createTellerWithdrawal(
        createValidTellerRequest(TRANSACTION_ID, TELLER_ID), createTellerAuth());
  }

  @Test
  @DisplayName("createTellerWithdrawal - successfully creates Teller cash withdrawal metadata")
  void createTellerWithdrawal_success() {
    TransactionHistory transaction = createCashWithdrawalTransaction();
    CashWithdrawalTellerRequest request = createValidTellerRequest(TRANSACTION_ID, TELLER_ID);
    Authentication auth = createTellerAuth();

    CashWithdrawalTellerResponse response =
        cashWithdrawalTellerService.createTellerWithdrawal(request, auth);

    assertThat(response).isNotNull();
    assertThat(response.getTransactionId()).isEqualTo(TRANSACTION_ID);
    assertThat(response.getWithdrawerIdentityNumber()).isEqualTo("ID001");
    assertThat(response.getWithdrawerName()).isEqualTo("John Doe");
    assertThat(response.getWithdrawalSlipNumber()).isEqualTo("WS001");
    assertThat(response.getBranchName()).isEqualTo("Main Branch");
    assertThat(response.getTellerId()).isEqualTo(TELLER_ID);
    assertThat(response.getWithdrawalId()).isNotNull();

    Optional<CashWithdrawalTeller> saved =
        cashWithdrawalTellerRepository.findByTransactionId(transaction);
    assertThat(saved).hasValueSatisfying(teller -> {
      assertThat(teller.getWithdrawerIdentityNumber()).isEqualTo("ID001");
      assertThat(teller.getTellerId()).isEqualTo(TELLER_ID);
    });
  }

  @Test
  @DisplayName("createTellerWithdrawal - throws exception when transaction not found")
  void createTellerWithdrawal_transactionNotFound_throwsException() {
    CashWithdrawalTellerRequest request = createValidTellerRequest("NONEXISTENT", TELLER_ID);
    Authentication auth = createTellerAuth();

    assertThatThrownBy(() -> cashWithdrawalTellerService.createTellerWithdrawal(request, auth))
        .isInstanceOf(EntityNotFoundException.class)
        .hasMessageContaining(CashWithdrawalTellerMessage.TELLER_WITHDRAWAL_TRANSACTION_NOT_FOUND.getDesc());
  }

  @Test
  @DisplayName("createTellerWithdrawal - throws exception when transaction is not a cash " +
      "withdrawal")
  void createTellerWithdrawal_invalidTransactionType_throwsException() {
    createTransferTransaction();
    CashWithdrawalTellerRequest request =
        createValidTellerRequest(TRANSFER_TRANSACTION_ID, TELLER_ID);
    Authentication auth = createTellerAuth();

    assertThatThrownBy(() -> cashWithdrawalTellerService.createTellerWithdrawal(request, auth))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Transaction is not a cash withdrawal");
  }

  @Test
  @DisplayName("createTellerWithdrawal - throws exception when Teller metadata already exists")
  void createTellerWithdrawal_duplicateTellerMetadata_throwsException() {
    createCashWithdrawalTransaction();
    CashWithdrawalTellerRequest request = createValidTellerRequest(TRANSACTION_ID, TELLER_ID);
    Authentication auth = createTellerAuth();

    cashWithdrawalTellerService.createTellerWithdrawal(request, auth);

    assertThatThrownBy(() -> cashWithdrawalTellerService.createTellerWithdrawal(request, auth))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining(CashWithdrawalTellerMessage.TELLER_WITHDRAWAL_METADATA_ALREADY_EXISTS.getDesc());
  }

  @Test
  @DisplayName("createTellerWithdrawal - throws exception when ATM metadata already exists for " +
      "transaction")
  void createTellerWithdrawal_atmMetadataExists_throwsException() {
    TransactionHistory transaction = createCashWithdrawalTransaction();

    CashWithdrawalAtm atmWithdrawal = new CashWithdrawalAtm();
    atmWithdrawal.setTransactionId(transaction);
    atmWithdrawal.setAtmId("ATM001");
    atmWithdrawal.setTerminalId("TERM001");
    atmWithdrawal.setReferenceNumber("REF001");
    atmWithdrawal.setDispenseStatus("SUCCESS");
    cashWithdrawalAtmRepository.save(atmWithdrawal);

    CashWithdrawalTellerRequest request = createValidTellerRequest(TRANSACTION_ID, TELLER_ID);
    Authentication auth = createTellerAuth();

    assertThatThrownBy(() -> cashWithdrawalTellerService.createTellerWithdrawal(request, auth))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining(CashWithdrawalTellerMessage.TELLER_WITHDRAWAL_ATM_METADATA_CONFLICT.getDesc());
  }

  @Test
  @DisplayName("createTellerWithdrawal - throws exception when teller ID does not match " +
      "authenticated user")
  void createTellerWithdrawal_tellerIdMismatch_throwsException() {
    createCashWithdrawalTransaction();
    CashWithdrawalTellerRequest request = createValidTellerRequest(TRANSACTION_ID, "TELLER002");
    Authentication auth = createTellerAuth();

    assertThatThrownBy(() -> cashWithdrawalTellerService.createTellerWithdrawal(request, auth))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage(
            CashWithdrawalTellerMessage.TELLER_WITHDRAWAL_TELLER_ID_MISMATCH
                .getDesc()
                .formatted(TELLER_ID, "TELLER002")
        );
  }

  @Test
  @DisplayName("createTellerWithdrawal - throws exception when authentication is null")
  void createTellerWithdrawal_nullAuth_throwsException() {
    createCashWithdrawalTransaction();
    CashWithdrawalTellerRequest request = createValidTellerRequest(TRANSACTION_ID, TELLER_ID);

    assertThatThrownBy(() -> cashWithdrawalTellerService.createTellerWithdrawal(request, null))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(CashWithdrawalTellerMessage.TELLER_WITHDRAWAL_UNAUTHENTICATED.getDesc());
  }

  @Test
  @DisplayName("createTellerWithdrawal - throws exception when authentication is not authenticated")
  void createTellerWithdrawal_unauthenticated_throwsException() {
    createCashWithdrawalTransaction();
    CashWithdrawalTellerRequest request = createValidTellerRequest(TRANSACTION_ID, TELLER_ID);
    Authentication auth = new TestingAuthenticationToken(TELLER_ID, "password");
    auth.setAuthenticated(false);

    assertThatThrownBy(() -> cashWithdrawalTellerService.createTellerWithdrawal(request, auth))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining(CashWithdrawalTellerMessage.TELLER_WITHDRAWAL_UNAUTHENTICATED.getDesc());
  }

  @Test
  @DisplayName("getTellerWithdrawalById - returns Teller withdrawal when found")
  void getTellerWithdrawalById_success() {
    CashWithdrawalTellerResponse created = createSavedTellerWithdrawal();

    Optional<CashWithdrawalTellerResponse> found =
        cashWithdrawalTellerService.getTellerWithdrawalById(created.getWithdrawalId());

    assertThat(found).hasValueSatisfying(response -> {
      assertThat(response.getWithdrawalId()).isEqualTo(created.getWithdrawalId());
      assertThat(response.getTransactionId()).isEqualTo(TRANSACTION_ID);
    });
  }

  @Test
  @DisplayName("getTellerWithdrawalById - returns empty when not found")
  void getTellerWithdrawalById_notFound_returnsEmpty() {
    Optional<CashWithdrawalTellerResponse> found =
        cashWithdrawalTellerService.getTellerWithdrawalById("NONEXISTENT");

    assertThat(found).isEmpty();
  }

  @Test
  @DisplayName("getTellerWithdrawalByTransactionId - returns Teller withdrawal when found")
  void getTellerWithdrawalByTransactionId_success() {
    CashWithdrawalTellerResponse created = createSavedTellerWithdrawal();

    Optional<CashWithdrawalTellerResponse> found =
        cashWithdrawalTellerService.getTellerWithdrawalByTransactionId(TRANSACTION_ID);

    assertThat(found).hasValueSatisfying(
        response -> assertThat(response.getWithdrawalId()).isEqualTo(created.getWithdrawalId()));
  }

  @Test
  @DisplayName("getTellerWithdrawalByTransactionId - returns empty when transaction not found")
  void getTellerWithdrawalByTransactionId_notFound_returnsEmpty() {
    Optional<CashWithdrawalTellerResponse> found =
        cashWithdrawalTellerService.getTellerWithdrawalByTransactionId("NONEXISTENT");

    assertThat(found).isEmpty();
  }

  @Test
  @DisplayName("existsByTransaction - returns true when Teller metadata exists")
  void existsByTransaction_returnsTrue() {
    TransactionHistory transaction = createCashWithdrawalTransaction();
    CashWithdrawalTellerRequest request = createValidTellerRequest(TRANSACTION_ID, TELLER_ID);
    cashWithdrawalTellerService.createTellerWithdrawal(request, createTellerAuth());

    assertThat(cashWithdrawalTellerService.existsByTransaction(transaction)).isTrue();
  }

  @Test
  @DisplayName("existsByTransaction - returns false when Teller metadata does not exist")
  void existsByTransaction_returnsFalse() {
    TransactionHistory transaction = createCashWithdrawalTransaction();

    assertThat(cashWithdrawalTellerService.existsByTransaction(transaction)).isFalse();
  }
}
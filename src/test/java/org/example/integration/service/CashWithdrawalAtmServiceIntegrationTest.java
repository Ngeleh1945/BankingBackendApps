package org.example.integration.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import org.example.dto.request.CashWithdrawalAtmRequest;
import org.example.dto.response.CashWithdrawalAtmResponse;
import org.example.entity.CashWithdrawalAtm;
import org.example.entity.CashWithdrawalTeller;
import org.example.entity.TransactionHistory;
import org.example.enums.CashWithdrawalAtmMessage;
import org.example.enums.TransactionStatus;
import org.example.enums.TransactionType;
import org.example.repository.CashWithdrawalAtmRepository;
import org.example.repository.CashWithdrawalTellerRepository;
import org.example.repository.TransactionHistoryRepository;
import org.example.service.CashWithdrawalAtmService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Testcontainers
class CashWithdrawalAtmServiceIntegrationTest extends AbstractServiceIntegrationTest {

  private static final String TRANSACTION_ID = "TXN-ATM-001";
  private static final String TRANSFER_TRANSACTION_ID = "TXN-TRANSFER-001";

  @Autowired
  private CashWithdrawalAtmService cashWithdrawalAtmService;

  @Autowired
  private CashWithdrawalAtmRepository cashWithdrawalAtmRepository;

  @Autowired
  private CashWithdrawalTellerRepository cashWithdrawalTellerRepository;

  @Autowired
  private TransactionHistoryRepository transactionHistoryRepository;

  @BeforeEach
  void setUp() {
    cashWithdrawalAtmRepository.deleteAll();
    cashWithdrawalTellerRepository.deleteAll();
    transactionHistoryRepository.deleteAll();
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

  private CashWithdrawalAtmRequest createValidAtmRequest(String transactionId) {
    return CashWithdrawalAtmRequest.builder()
        .transactionId(transactionId)
        .atmId("ATM001")
        .terminalId("TERM001")
        .referenceNumber("REF001")
        .dispenseStatus("SUCCESS")
        .build();
  }

  private CashWithdrawalAtmResponse createSavedAtmWithdrawal() {
    createCashWithdrawalTransaction();
    return cashWithdrawalAtmService.createAtmWithdrawal(createValidAtmRequest(TRANSACTION_ID));
  }

  @Test
  @DisplayName("createAtmWithdrawal - successfully creates ATM cash withdrawal metadata")
  void createAtmWithdrawal_success() {
    TransactionHistory transaction = createCashWithdrawalTransaction();
    CashWithdrawalAtmRequest request = createValidAtmRequest(TRANSACTION_ID);

    CashWithdrawalAtmResponse response = cashWithdrawalAtmService.createAtmWithdrawal(request);

    assertThat(response).isNotNull();
    assertThat(response.getTransactionId()).isEqualTo(TRANSACTION_ID);
    assertThat(response.getAtmId()).isEqualTo("ATM001");
    assertThat(response.getTerminalId()).isEqualTo("TERM001");
    assertThat(response.getReferenceNumber()).isEqualTo("REF001");
    assertThat(response.getDispenseStatus()).isEqualTo("SUCCESS");
    assertThat(response.getWithdrawalId()).isNotNull();

    Optional<CashWithdrawalAtm> saved = cashWithdrawalAtmRepository.findByTransactionId(transaction);
    assertThat(saved).hasValueSatisfying(
        atm -> assertThat(atm.getAtmId()).isEqualTo("ATM001"));
  }

  @Test
  @DisplayName("createAtmWithdrawal - throws exception when transaction not found")
  void createAtmWithdrawal_transactionNotFound_throwsException() {
    CashWithdrawalAtmRequest request = createValidAtmRequest("NONEXISTENT");

    assertThatThrownBy(() -> cashWithdrawalAtmService.createAtmWithdrawal(request))
        .isInstanceOf(EntityNotFoundException.class)
        .hasMessageContaining(CashWithdrawalAtmMessage.ATM_WITHDRAWAL_TRANSACTION_NOT_FOUND.getDesc());
  }

  @Test
  @DisplayName("createAtmWithdrawal - throws exception when transaction is not a cash withdrawal")
  void createAtmWithdrawal_invalidTransactionType_throwsException() {
    createTransferTransaction();
    CashWithdrawalAtmRequest request = createValidAtmRequest(TRANSFER_TRANSACTION_ID);

    assertThatThrownBy(() -> cashWithdrawalAtmService.createAtmWithdrawal(request))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Transaction is not a cash withdrawal");
  }

  @Test
  @DisplayName("createAtmWithdrawal - throws exception when ATM metadata already exists")
  void createAtmWithdrawal_duplicateAtmMetadata_throwsException() {
    createCashWithdrawalTransaction();
    CashWithdrawalAtmRequest request = createValidAtmRequest(TRANSACTION_ID);

    cashWithdrawalAtmService.createAtmWithdrawal(request);

    assertThatThrownBy(() -> cashWithdrawalAtmService.createAtmWithdrawal(request))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining(CashWithdrawalAtmMessage.ATM_WITHDRAWAL_METADATA_ALREADY_EXISTS.getDesc());
  }

  @Test
  @DisplayName("createAtmWithdrawal - throws exception when Teller metadata already exists for transaction")
  void createAtmWithdrawal_tellerMetadataExists_throwsException() {
    TransactionHistory transaction = createCashWithdrawalTransaction();

    CashWithdrawalTeller tellerWithdrawal = new CashWithdrawalTeller();
    tellerWithdrawal.setTransactionId(transaction);
    tellerWithdrawal.setWithdrawerIdentityNumber("ID001");
    tellerWithdrawal.setWithdrawerName("John Doe");
    tellerWithdrawal.setWithdrawalSlipNumber("WS001");
    tellerWithdrawal.setBranchName("Main Branch");
    tellerWithdrawal.setTellerId("TELLER001");
    cashWithdrawalTellerRepository.save(tellerWithdrawal);

    CashWithdrawalAtmRequest request = createValidAtmRequest(TRANSACTION_ID);

    assertThatThrownBy(() -> cashWithdrawalAtmService.createAtmWithdrawal(request))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining(CashWithdrawalAtmMessage.ATM_WITHDRAWAL_TELLER_METADATA_CONFLICT.getDesc());
  }

  @Test
  @DisplayName("getAtmWithdrawalById - returns ATM withdrawal when found")
  void getAtmWithdrawalById_success() {
    CashWithdrawalAtmResponse created = createSavedAtmWithdrawal();

    Optional<CashWithdrawalAtmResponse> found =
        cashWithdrawalAtmService.getAtmWithdrawalById(created.getWithdrawalId());

    assertThat(found).hasValueSatisfying(response -> {
      assertThat(response.getWithdrawalId()).isEqualTo(created.getWithdrawalId());
      assertThat(response.getTransactionId()).isEqualTo(TRANSACTION_ID);
    });
  }

  @Test
  @DisplayName("getAtmWithdrawalById - returns empty when not found")
  void getAtmWithdrawalById_notFound_returnsEmpty() {
    Optional<CashWithdrawalAtmResponse> found =
        cashWithdrawalAtmService.getAtmWithdrawalById("NONEXISTENT");

    assertThat(found).isEmpty();
  }

  @Test
  @DisplayName("getAtmWithdrawalByTransactionId - returns ATM withdrawal when found")
  void getAtmWithdrawalByTransactionId_success() {
    CashWithdrawalAtmResponse created = createSavedAtmWithdrawal();

    Optional<CashWithdrawalAtmResponse> found =
        cashWithdrawalAtmService.getAtmWithdrawalByTransactionId(TRANSACTION_ID);

    assertThat(found).hasValueSatisfying(
        response -> assertThat(response.getWithdrawalId()).isEqualTo(created.getWithdrawalId()));
  }

  @Test
  @DisplayName("getAtmWithdrawalByTransactionId - returns empty when transaction not found")
  void getAtmWithdrawalByTransactionId_notFound_returnsEmpty() {
    Optional<CashWithdrawalAtmResponse> found =
        cashWithdrawalAtmService.getAtmWithdrawalByTransactionId("NONEXISTENT");

    assertThat(found).isEmpty();
  }

  @Test
  @DisplayName("updateDispenseStatus - successfully updates dispense status")
  void updateDispenseStatus_success() {
    CashWithdrawalAtmResponse created = createSavedAtmWithdrawal();

    CashWithdrawalAtmResponse updated = cashWithdrawalAtmService.updateDispenseStatus(
        created.getWithdrawalId(), "FAILED");

    assertThat(updated.getDispenseStatus()).isEqualTo("FAILED");

    Optional<CashWithdrawalAtm> saved = cashWithdrawalAtmRepository.findById(created.getWithdrawalId());
    assertThat(saved).hasValueSatisfying(
        atm -> assertThat(atm.getDispenseStatus()).isEqualTo("FAILED"));
  }

  @Test
  @DisplayName("updateDispenseStatus - throws exception when withdrawal not found")
  void updateDispenseStatus_notFound_throwsException() {
    assertThatThrownBy(() -> cashWithdrawalAtmService.updateDispenseStatus("NONEXISTENT", "SUCCESS"))
        .isInstanceOf(EntityNotFoundException.class)
        .hasMessageContaining(CashWithdrawalAtmMessage.ATM_WITHDRAWAL_NOT_FOUND.getDesc());
  }

  @Test
  @DisplayName("updateDispenseStatus - throws exception for invalid dispense status")
  void updateDispenseStatus_invalidStatus_throwsException() {
    String withdrawalId = createSavedAtmWithdrawal().getWithdrawalId();

    assertThatThrownBy(() -> cashWithdrawalAtmService.updateDispenseStatus(
        withdrawalId, "INVALID_STATUS"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage(
            CashWithdrawalAtmMessage.ATM_WITHDRAWAL_INVALID_DISPENSE_STATUS
                .getDesc()
                .formatted("INVALID_STATUS")
        );
  }

  @ParameterizedTest(name = "accepts dispense status {0}")
  @ValueSource(strings = {"PENDING", "SUCCESS", "FAILED"})
  @DisplayName("updateDispenseStatus - accepts valid dispense status values")
  void updateDispenseStatus_validStatuses(String status) {
    CashWithdrawalAtmResponse created = createSavedAtmWithdrawal();

    CashWithdrawalAtmResponse updated = cashWithdrawalAtmService.updateDispenseStatus(
        created.getWithdrawalId(), status);

    assertThat(updated.getDispenseStatus()).isEqualTo(status);
  }

  @Test
  @DisplayName("existsByTransaction - returns true when ATM metadata exists")
  void existsByTransaction_returnsTrue() {
    TransactionHistory transaction = createCashWithdrawalTransaction();
    cashWithdrawalAtmService.createAtmWithdrawal(createValidAtmRequest(TRANSACTION_ID));

    assertThat(cashWithdrawalAtmService.existsByTransaction(transaction)).isTrue();
  }

  @Test
  @DisplayName("existsByTransaction - returns false when ATM metadata does not exist")
  void existsByTransaction_returnsFalse() {
    TransactionHistory transaction = createCashWithdrawalTransaction();

    assertThat(cashWithdrawalAtmService.existsByTransaction(transaction)).isFalse();
  }
}
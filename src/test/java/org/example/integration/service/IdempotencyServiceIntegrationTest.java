package org.example.integration.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.persistence.EntityManager;
import java.util.Optional;
import java.util.function.Consumer;
import org.example.entity.IdempotencyRecord;
import org.example.enums.IdempotencyStatus;
import org.example.repository.IdempotencyRepository;
import org.example.service.IdempotencyService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Integration tests for {@link IdempotencyService} running against a real database provided by
 * Testcontainers.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("test")
@Import({ServiceTestcontainersConfiguration.class, ServiceTestPropertiesConfiguration.class})
@Transactional
class IdempotencyServiceIntegrationTest {

  private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

  @Autowired
  private IdempotencyService idempotencyService;

  @Autowired
  private IdempotencyRepository idempotencyRepository;

  @Autowired
  private EntityManager entityManager;

  @Autowired
  private PlatformTransactionManager transactionManager;

  /**
   * Parses a JSON string so two JSON values can be compared by content instead of by text.
   * This is needed because a JSON column may normalize whitespace and property order.
   */
  private static JsonNode toJson(String json) {
    return JSON_MAPPER.readTree(json);
  }

  @Test
  @DisplayName("Create new idempotency request - persists record with IN_PROGRESS status")
  void createRequestPersistsRecordWithInProgressStatus() {
    String ownerIdentifier = "owner-create-001";
    String operationType = "CASH_WITHDRAWAL";
    String idempotencyKey = "idem-create-001";
    String requestHash = "hash-create-test";

    IdempotencyRecord created = idempotencyService.createRequest(
        ownerIdentifier,
        operationType,
        idempotencyKey,
        requestHash
    );

    assertThat(created).isNotNull();
    assertThat(created.getIdempotencyId()).isNotNull();
    assertThat(created.getOwnerIdentifier()).isEqualTo(ownerIdentifier);
    assertThat(created.getOperationType()).isEqualTo(operationType);
    assertThat(created.getIdempotencyKey()).isEqualTo(idempotencyKey);
    assertThat(created.getRequestHash()).isEqualTo(requestHash);
    assertThat(created.getStatus()).isEqualTo(IdempotencyStatus.IN_PROGRESS);
    assertThat(created.getResponseBody()).isNull();
    assertThat(created.getCreatedAt()).isNotNull();
    assertThat(created.getUpdatedAt()).isNotNull();

    Optional<IdempotencyRecord> found = idempotencyRepository
        .findByOwnerIdentifierAndOperationTypeAndIdempotencyKey(
            ownerIdentifier, operationType, idempotencyKey
        );

    assertThat(found).isPresent();
    assertThat(found.get().getStatus()).isEqualTo(IdempotencyStatus.IN_PROGRESS);
  }

  @Test
  @DisplayName("Find existing request returns matching record")
  void findExistingRequestReturnsMatchingRecord() {
    String ownerIdentifier = "owner-find-001";
    String operationType = "TRANSFER";
    String idempotencyKey = "idem-find-001";
    String requestHash = "hash-find-test";

    idempotencyService.createRequest(ownerIdentifier, operationType, idempotencyKey, requestHash);

    Optional<IdempotencyRecord> found = idempotencyService.findExistingRequest(
        ownerIdentifier, operationType, idempotencyKey
    );

    assertThat(found).isPresent();
    assertThat(found.get().getOwnerIdentifier()).isEqualTo(ownerIdentifier);
    assertThat(found.get().getOperationType()).isEqualTo(operationType);
    assertThat(found.get().getIdempotencyKey()).isEqualTo(idempotencyKey);
    assertThat(found.get().getRequestHash()).isEqualTo(requestHash);
    assertThat(found.get().getStatus()).isEqualTo(IdempotencyStatus.IN_PROGRESS);
  }

  @Test
  @DisplayName("Find non-existing request returns empty Optional")
  void findNonExistingRequestReturnsEmpty() {
    Optional<IdempotencyRecord> found = idempotencyService.findExistingRequest(
        "owner-none", "TRANSFER", "non-existent-key"
    );

    assertThat(found).isEmpty();
  }

  @Test
  @DisplayName("Complete existing request changes status to COMPLETED and stores response body")
  void completeRequestChangesStatusAndStoresResponseBody() {
    String ownerIdentifier = "owner-complete-001";
    String operationType = "CASH_DEPOSIT";
    String idempotencyKey = "idem-complete-001";
    String requestHash = "hash-complete-test";
    String responseBody = "{\"transactionId\":\"TX-999\",\"amount\":50000,\"status\":\"SUCCESS\"}";

    IdempotencyRecord created = idempotencyService.createRequest(
        ownerIdentifier, operationType, idempotencyKey, requestHash
    );

    idempotencyService.completeRequest(created, responseBody);

    entityManager.flush();
    entityManager.clear();

    Optional<IdempotencyRecord> completed = idempotencyRepository
        .findByOwnerIdentifierAndOperationTypeAndIdempotencyKey(
            ownerIdentifier, operationType, idempotencyKey
        );

    assertThat(completed).isPresent();
    assertThat(completed.get().getStatus()).isEqualTo(IdempotencyStatus.COMPLETED);
    assertThat(toJson(completed.get().getResponseBody())).isEqualTo(toJson(responseBody));
    assertThat(completed.get().getIdempotencyKey()).isEqualTo(idempotencyKey);
    assertThat(completed.get().getOwnerIdentifier()).isEqualTo(ownerIdentifier);
    assertThat(completed.get().getOperationType()).isEqualTo(operationType);
    assertThat(completed.get().getRequestHash()).isEqualTo(requestHash);
  }

  @Test
  @DisplayName("Completing request preserves original identifiers and request hash")
  void completeRequestPreservesOriginalData() {
    String ownerIdentifier = "owner-preserve-001";
    String operationType = "TRANSFER";
    String idempotencyKey = "idem-preserve-001";
    String requestHash = "hash-preserve-test";
    String responseBody = "{\"result\":\"completed\"}";

    IdempotencyRecord created = idempotencyService.createRequest(
        ownerIdentifier, operationType, idempotencyKey, requestHash
    );

    idempotencyService.completeRequest(created, responseBody);

    entityManager.flush();
    entityManager.clear();

    Optional<IdempotencyRecord> completed = idempotencyRepository
        .findByOwnerIdentifierAndOperationTypeAndIdempotencyKey(
            ownerIdentifier, operationType, idempotencyKey
        );

    assertThat(completed).isPresent();
    assertThat(completed.get().getIdempotencyId()).isEqualTo(created.getIdempotencyId());
    assertThat(completed.get().getOwnerIdentifier()).isEqualTo(ownerIdentifier);
    assertThat(completed.get().getOperationType()).isEqualTo(operationType);
    assertThat(completed.get().getIdempotencyKey()).isEqualTo(idempotencyKey);
    assertThat(completed.get().getRequestHash()).isEqualTo(requestHash);
    assertThat(completed.get().getStatus()).isEqualTo(IdempotencyStatus.COMPLETED);
    assertThat(toJson(completed.get().getResponseBody())).isEqualTo(toJson(responseBody));
  }

  @Test
  @DisplayName("Separate requests with different scopes do not interfere")
  void separateRequestsDifferentScopesDoNotInterfere() {
    IdempotencyRecord request1 = idempotencyService.createRequest(
        "owner-A", "CASH_WITHDRAWAL", "idem-shared", "hash-A"
    );
    IdempotencyRecord request2 = idempotencyService.createRequest(
        "owner-B", "CASH_WITHDRAWAL", "idem-shared", "hash-B"
    );
    IdempotencyRecord request3 = idempotencyService.createRequest(
        "owner-A", "CASH_DEPOSIT", "idem-shared", "hash-A-deposit"
    );

    idempotencyService.completeRequest(request1, "{\"result\":\"owner-A withdrawal\"}");
    idempotencyService.completeRequest(request2, "{\"result\":\"owner-B withdrawal\"}");
    idempotencyService.completeRequest(request3, "{\"result\":\"owner-A deposit\"}");

    entityManager.flush();
    entityManager.clear();

    Optional<IdempotencyRecord> found1 = idempotencyService.findExistingRequest(
        "owner-A", "CASH_WITHDRAWAL", "idem-shared"
    );
    Optional<IdempotencyRecord> found2 = idempotencyService.findExistingRequest(
        "owner-B", "CASH_WITHDRAWAL", "idem-shared"
    );
    Optional<IdempotencyRecord> found3 = idempotencyService.findExistingRequest(
        "owner-A", "CASH_DEPOSIT", "idem-shared"
    );

    assertThat(found1).isPresent();
    assertThat(found1.get().getStatus()).isEqualTo(IdempotencyStatus.COMPLETED);
    assertThat(toJson(found1.get().getResponseBody()))
        .isEqualTo(toJson("{\"result\":\"owner-A withdrawal\"}"));

    assertThat(found2).isPresent();
    assertThat(found2.get().getStatus()).isEqualTo(IdempotencyStatus.COMPLETED);
    assertThat(toJson(found2.get().getResponseBody()))
        .isEqualTo(toJson("{\"result\":\"owner-B withdrawal\"}"));

    assertThat(found3).isPresent();
    assertThat(found3.get().getStatus()).isEqualTo(IdempotencyStatus.COMPLETED);
    assertThat(toJson(found3.get().getResponseBody()))
        .isEqualTo(toJson("{\"result\":\"owner-A deposit\"}"));
  }

  /**
   * Runs in its own real transaction instead of the test-managed one, because an exception
   * caught inside a test-managed transaction does not roll that transaction back.
   */
  @Test
  @Transactional(propagation = Propagation.NOT_SUPPORTED)
  @DisplayName("Transaction rollback - record not persisted after rollback")
  void transactionRollbackDoesNotPersistRecord() {
    String ownerIdentifier = "owner-rollback-001";
    String operationType = "TRANSFER";
    String idempotencyKey = "idem-rollback-001";
    String requestHash = "hash-rollback-test";

    TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
    Consumer<TransactionStatus> createThenFail = status -> {
      idempotencyService.createRequest(ownerIdentifier, operationType, idempotencyKey, requestHash);
      throw new IllegalStateException("Forced rollback");
    };

    assertThatThrownBy(() -> transactionTemplate.executeWithoutResult(createThenFail))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Forced rollback");

    Optional<IdempotencyRecord> found = idempotencyRepository
        .findByOwnerIdentifierAndOperationTypeAndIdempotencyKey(
            ownerIdentifier, operationType, idempotencyKey
        );

    assertThat(found).isEmpty();
  }

  @Test
  @DisplayName("Service operations participate in existing transaction")
  void serviceOperationsParticipateInExistingTransaction() {
    String ownerIdentifier = "owner-txn-participation";
    String operationType = "CASH_WITHDRAWAL";
    String idempotencyKey = "idem-txn-participation";
    String requestHash = "hash-txn-participation";

    IdempotencyRecord created = idempotencyService.createRequest(
        ownerIdentifier, operationType, idempotencyKey, requestHash
    );

    assertThat(created.getStatus()).isEqualTo(IdempotencyStatus.IN_PROGRESS);

    idempotencyService.completeRequest(created, "{\"status\":\"done\"}");

    entityManager.flush();
    entityManager.clear();

    Optional<IdempotencyRecord> found = idempotencyRepository
        .findByOwnerIdentifierAndOperationTypeAndIdempotencyKey(
            ownerIdentifier, operationType, idempotencyKey
        );

    assertThat(found).isPresent();
    assertThat(found.get().getStatus()).isEqualTo(IdempotencyStatus.COMPLETED);
  }

  @Test
  @DisplayName("Duplicate scope in same transaction throws DataIntegrityViolationException")
  void duplicateScopeInSameTransactionThrowsException() {
    String ownerIdentifier = "owner-duplicate-txn";
    String operationType = "TRANSFER";
    String idempotencyKey = "idem-duplicate-txn";
    String requestHash = "hash-duplicate-txn";

    idempotencyService.createRequest(ownerIdentifier, operationType, idempotencyKey, requestHash);

    assertThatThrownBy(() ->
        idempotencyService.createRequest(
            ownerIdentifier, operationType, idempotencyKey, "different-hash")
    ).isInstanceOf(DataIntegrityViolationException.class);
  }
}
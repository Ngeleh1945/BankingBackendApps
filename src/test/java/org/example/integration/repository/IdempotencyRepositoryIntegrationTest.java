package org.example.integration.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.persistence.EntityManager;
import java.util.Optional;
import org.example.entity.IdempotencyRecord;
import org.example.enums.IdempotencyStatus;
import org.example.repository.IdempotencyRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Integration tests for {@link IdempotencyRepository} running against a real database
 * provided by Testcontainers.
 */
@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
@Import(TestcontainersConfiguration.class)
class IdempotencyRepositoryIntegrationTest {

  @Autowired
  private IdempotencyRepository idempotencyRepository;

  @Autowired
  private EntityManager entityManager;

  private IdempotencyRecord createRecord(
      String ownerIdentifier,
      String operationType,
      String idempotencyKey,
      String requestHash,
      IdempotencyStatus status
  ) {
    IdempotencyRecord idempotencyRecord = new IdempotencyRecord();
    idempotencyRecord.setOwnerIdentifier(ownerIdentifier);
    idempotencyRecord.setOperationType(operationType);
    idempotencyRecord.setIdempotencyKey(idempotencyKey);
    idempotencyRecord.setRequestHash(requestHash);
    idempotencyRecord.setStatus(status);
    return idempotencyRecord;
  }

  @Test
  @DisplayName("Save and retrieve idempotency record by scope")
  void saveAndFindByScope() {
    IdempotencyRecord idempotencyRecord = createRecord(
        "owner-123",
        "CASH_WITHDRAWAL",
        "idem-key-001",
        "hash-abc123",
        IdempotencyStatus.IN_PROGRESS
    );

    IdempotencyRecord saved = idempotencyRepository.saveAndFlush(idempotencyRecord);

    assertThat(saved).isNotNull();
    assertThat(saved.getIdempotencyId()).isNotNull();
    assertThat(saved.getOwnerIdentifier()).isEqualTo("owner-123");
    assertThat(saved.getOperationType()).isEqualTo("CASH_WITHDRAWAL");
    assertThat(saved.getIdempotencyKey()).isEqualTo("idem-key-001");
    assertThat(saved.getRequestHash()).isEqualTo("hash-abc123");
    assertThat(saved.getStatus()).isEqualTo(IdempotencyStatus.IN_PROGRESS);
    assertThat(saved.getCreatedAt()).isNotNull();
    assertThat(saved.getUpdatedAt()).isNotNull();

    Optional<IdempotencyRecord> found = idempotencyRepository
        .findByOwnerIdentifierAndOperationTypeAndIdempotencyKey(
            "owner-123",
            "CASH_WITHDRAWAL",
            "idem-key-001"
        );

    assertThat(found).isPresent();
    assertThat(found.get().getIdempotencyId()).isEqualTo(saved.getIdempotencyId());
    assertThat(found.get().getRequestHash()).isEqualTo("hash-abc123");
    assertThat(found.get().getStatus()).isEqualTo(IdempotencyStatus.IN_PROGRESS);
  }

  @Test
  @DisplayName("existsByOwnerIdentifierAndOperationTypeAndIdempotencyKey returns true for existing record")
  void existsByScopeReturnsTrue() {
    IdempotencyRecord idempotencyRecord = createRecord(
        "owner-456",
        "TRANSFER",
        "idem-key-002",
        "hash-def456",
        IdempotencyStatus.COMPLETED
    );
    idempotencyRepository.saveAndFlush(idempotencyRecord);

    boolean exists = idempotencyRepository
        .existsByOwnerIdentifierAndOperationTypeAndIdempotencyKey(
            "owner-456",
            "TRANSFER",
            "idem-key-002"
        );

    assertThat(exists).isTrue();
  }

  @Test
  @DisplayName("existsByOwnerIdentifierAndOperationTypeAndIdempotencyKey returns false for non-existing record")
  void existsByScopeReturnsFalse() {
    boolean exists = idempotencyRepository
        .existsByOwnerIdentifierAndOperationTypeAndIdempotencyKey(
            "owner-999",
            "TRANSFER",
            "non-existent-key"
        );

    assertThat(exists).isFalse();
  }

  @Test
  @DisplayName("Different owners can use same idempotency key for same operation")
  void differentOwnersSameKeyAndOperation() {
    IdempotencyRecord record1 = createRecord(
        "owner-A",
        "CASH_DEPOSIT",
        "shared-key",
        "hash-owner-a",
        IdempotencyStatus.IN_PROGRESS
    );
    IdempotencyRecord record2 = createRecord(
        "owner-B",
        "CASH_DEPOSIT",
        "shared-key",
        "hash-owner-b",
        IdempotencyStatus.IN_PROGRESS
    );

    idempotencyRepository.saveAndFlush(record1);
    idempotencyRepository.saveAndFlush(record2);

    Optional<IdempotencyRecord> foundA = idempotencyRepository
        .findByOwnerIdentifierAndOperationTypeAndIdempotencyKey(
            "owner-A", "CASH_DEPOSIT", "shared-key"
        );
    Optional<IdempotencyRecord> foundB = idempotencyRepository
        .findByOwnerIdentifierAndOperationTypeAndIdempotencyKey(
            "owner-B", "CASH_DEPOSIT", "shared-key"
        );

    assertThat(foundA).isPresent();
    assertThat(foundB).isPresent();
    assertThat(foundA.get().getRequestHash()).isEqualTo("hash-owner-a");
    assertThat(foundB.get().getRequestHash()).isEqualTo("hash-owner-b");
    assertThat(foundA.get().getIdempotencyId()).isNotEqualTo(foundB.get().getIdempotencyId());
  }

  @Test
  @DisplayName("Same owner can use same idempotency key for different operations")
  void sameOwnerDifferentOperations() {
    IdempotencyRecord record1 = createRecord(
        "owner-789",
        "CASH_WITHDRAWAL",
        "idem-key-003",
        "hash-withdrawal",
        IdempotencyStatus.IN_PROGRESS
    );
    IdempotencyRecord record2 = createRecord(
        "owner-789",
        "CASH_DEPOSIT",
        "idem-key-003",
        "hash-deposit",
        IdempotencyStatus.COMPLETED
    );

    idempotencyRepository.saveAndFlush(record1);
    idempotencyRepository.saveAndFlush(record2);

    Optional<IdempotencyRecord> foundWithdrawal = idempotencyRepository
        .findByOwnerIdentifierAndOperationTypeAndIdempotencyKey(
            "owner-789", "CASH_WITHDRAWAL", "idem-key-003"
        );
    Optional<IdempotencyRecord> foundDeposit = idempotencyRepository
        .findByOwnerIdentifierAndOperationTypeAndIdempotencyKey(
            "owner-789", "CASH_DEPOSIT", "idem-key-003"
        );

    assertThat(foundWithdrawal).isPresent();
    assertThat(foundDeposit).isPresent();
    assertThat(foundWithdrawal.get().getOperationType()).isEqualTo("CASH_WITHDRAWAL");
    assertThat(foundDeposit.get().getOperationType()).isEqualTo("CASH_DEPOSIT");
    assertThat(foundWithdrawal.get().getRequestHash()).isEqualTo("hash-withdrawal");
    assertThat(foundDeposit.get().getRequestHash()).isEqualTo("hash-deposit");
  }

  @Test
  @DisplayName("Duplicate scope combination violates unique constraint")
  void duplicateScopeThrowsException() {
    IdempotencyRecord record1 = createRecord(
        "owner-dup",
        "TRANSFER",
        "duplicate-key",
        "hash-1",
        IdempotencyStatus.IN_PROGRESS
    );
    idempotencyRepository.saveAndFlush(record1);

    IdempotencyRecord record2 = createRecord(
        "owner-dup",
        "TRANSFER",
        "duplicate-key",
        "hash-2",
        IdempotencyStatus.COMPLETED
    );

    assertThatThrownBy(() -> idempotencyRepository.saveAndFlush(record2))
        .isInstanceOf(DataIntegrityViolationException.class);
  }

  @Test
  @DisplayName("Record status and request hash are persisted correctly")
  void statusAndRequestHashPersisted() {
    IdempotencyRecord idempotencyRecord = createRecord(
        "owner-status",
        "CASH_WITHDRAWAL",
        "idem-status",
        "hash-status-test",
        IdempotencyStatus.COMPLETED
    );
    idempotencyRepository.saveAndFlush(idempotencyRecord);

    entityManager.clear();

    Optional<IdempotencyRecord> found = idempotencyRepository
        .findByOwnerIdentifierAndOperationTypeAndIdempotencyKey(
            "owner-status", "CASH_WITHDRAWAL", "idem-status"
        );

    assertThat(found).isPresent();
    assertThat(found.get().getStatus()).isEqualTo(IdempotencyStatus.COMPLETED);
    assertThat(found.get().getRequestHash()).isEqualTo("hash-status-test");
  }

  @Test
  @DisplayName("Response body is persisted and retrieved correctly using JSON column")
  void responseBodyPersistedAndRetrieved() {
    String responseJson =
        "{\"transactionId\":\"TX-123\",\"amount\":100000,\"status\":\"SUCCESS\"}";

    IdempotencyRecord idempotencyRecord = createRecord(
        "owner-response",
        "TRANSFER",
        "idem-response",
        "hash-response",
        IdempotencyStatus.COMPLETED
    );
    idempotencyRecord.setResponseBody(responseJson);

    idempotencyRepository.saveAndFlush(idempotencyRecord);

    entityManager.clear();

    Optional<IdempotencyRecord> found = idempotencyRepository
        .findByOwnerIdentifierAndOperationTypeAndIdempotencyKey(
            "owner-response", "TRANSFER", "idem-response"
        );

    assertThat(found).isPresent();

    ObjectMapper objectMapper = new ObjectMapper();

    JsonNode expectedJson = objectMapper.readTree(responseJson);
    JsonNode actualJson = objectMapper.readTree(found.get().getResponseBody());

    assertThat(actualJson).isEqualTo(expectedJson);
  }

  @Test
  @DisplayName("findByScopeWithLock retrieves record with pessimistic write lock")
  @Transactional
  void findByScopeWithLockRetrievesLockedRecord() {
    IdempotencyRecord idempotencyRecord = createRecord(
        "owner-lock",
        "CASH_WITHDRAWAL",
        "idem-lock",
        "hash-lock",
        IdempotencyStatus.IN_PROGRESS
    );
    idempotencyRepository.saveAndFlush(idempotencyRecord);

    Optional<IdempotencyRecord> locked = idempotencyRepository
        .findByScopeWithLock("owner-lock", "CASH_WITHDRAWAL", "idem-lock");

    assertThat(locked).isPresent();
    assertThat(locked.get().getIdempotencyId()).isEqualTo(idempotencyRecord.getIdempotencyId());
    assertThat(locked.get().getStatus()).isEqualTo(IdempotencyStatus.IN_PROGRESS);
  }

  @Test
  @DisplayName("findByScopeWithLock returns empty for non-existing record")
  @Transactional
  void findByScopeWithLockReturnsEmptyForNonExisting() {
    Optional<IdempotencyRecord> locked = idempotencyRepository
        .findByScopeWithLock("owner-none", "TRANSFER", "non-existent");

    assertThat(locked).isEmpty();
  }

  @Test
  @DisplayName("findByScopeWithLock works within active transaction")
  @Transactional
  void findByScopeWithLockWorksInTransaction() {
    IdempotencyRecord idempotencyRecord = createRecord(
        "owner-txn",
        "CASH_DEPOSIT",
        "idem-txn",
        "hash-txn",
        IdempotencyStatus.IN_PROGRESS
    );
    idempotencyRepository.saveAndFlush(idempotencyRecord);

    Optional<IdempotencyRecord> locked = idempotencyRepository
        .findByScopeWithLock("owner-txn", "CASH_DEPOSIT", "idem-txn");

    assertThat(locked).isPresent();
    locked.get().setStatus(IdempotencyStatus.COMPLETED);
    locked.get().setResponseBody("{\"result\":\"ok\"}");
    idempotencyRepository.saveAndFlush(locked.get());

    Optional<IdempotencyRecord> verified = idempotencyRepository
        .findByOwnerIdentifierAndOperationTypeAndIdempotencyKey(
            "owner-txn", "CASH_DEPOSIT", "idem-txn"
        );

    assertThat(verified).isPresent();
    assertThat(verified.get().getStatus()).isEqualTo(IdempotencyStatus.COMPLETED);
    assertThat(verified.get().getResponseBody()).isEqualTo("{\"result\":\"ok\"}");
  }
}
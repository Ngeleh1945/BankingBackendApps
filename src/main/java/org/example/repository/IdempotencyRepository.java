package org.example.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.example.entity.IdempotencyRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repository for {@link IdempotencyRecord} entities, used to make sure a request that is
 * repeated with the same idempotency key is processed only once.
 */
public interface IdempotencyRepository
    extends JpaRepository<IdempotencyRecord, String> {

  /**
   * Finds an idempotency record by its scope without acquiring a lock.
   *
   * @param ownerIdentifier the identifier of the owner that made the request
   * @param operationType the type of operation the idempotency key belongs to
   * @param idempotencyKey the unique key supplied by the client for the operation
   * @return an {@link Optional} containing the matching record, or empty if none exists
   */
  Optional<IdempotencyRecord> findByOwnerIdentifierAndOperationTypeAndIdempotencyKey(
      String ownerIdentifier,
      String operationType,
      String idempotencyKey
  );

  /**
   * Finds an idempotency record by its scope and acquires a pessimistic write lock on it,
   * so concurrent requests with the same scope are serialized until the current transaction
   * completes. This method must be called within a transaction.
   *
   * @param ownerIdentifier the identifier of the owner that made the request
   * @param operationType the type of operation the idempotency key belongs to
   * @param idempotencyKey the unique key supplied by the client for the operation
   * @return an {@link Optional} containing the locked record, or empty if none exists
   */
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query(
      """
      SELECT i
      FROM IdempotencyRecord i
      WHERE i.ownerIdentifier = :ownerIdentifier
        AND i.operationType = :operationType
        AND i.idempotencyKey = :idempotencyKey
      """)
  Optional<IdempotencyRecord> findByScopeWithLock(
      @Param("ownerIdentifier") String ownerIdentifier,
      @Param("operationType") String operationType,
      @Param("idempotencyKey") String idempotencyKey
  );

  /**
   * Checks whether an idempotency record exists for the given scope.
   *
   * @param ownerIdentifier the identifier of the owner that made the request
   * @param operationType the type of operation the idempotency key belongs to
   * @param idempotencyKey the unique key supplied by the client for the operation
   * @return {@code true} if a matching record exists, otherwise {@code false}
   */
  boolean existsByOwnerIdentifierAndOperationTypeAndIdempotencyKey(
      String ownerIdentifier,
      String operationType,
      String idempotencyKey
  );

  /**
   * Inserts a new in-progress idempotency record if no matching record already exists.
   *
   * @param idempotencyId   unique identifier for the idempotency record
   * @param ownerIdentifier identifier of the account, user, or caller owning the request
   * @param operationType   type or name of the operation being performed
   * @param idempotencyKey  unique key provided by the client for the request
   * @param requestHash     hash of the request payload used to detect conflicting retries
   */
  @Modifying
  @Query(value =
      """
      INSERT INTO idempotency_records (
          idempotency_id,
          idempotency_key,
          owner_identifier,
          operation_type,
          request_hash,
          status,
          created_at,
          updated_at
      )
      VALUES (
          :idempotencyId,
          :idempotencyKey,
          :ownerIdentifier,
          :operationType,
          :requestHash,
          'IN_PROGRESS',
          CURRENT_TIMESTAMP(6),
          CURRENT_TIMESTAMP(6)
      )
      ON DUPLICATE KEY UPDATE
          idempotency_id = idempotency_id
      """, nativeQuery = true)
  void insertIfAbsent(
      @Param("idempotencyId") String idempotencyId,
      @Param("ownerIdentifier") String ownerIdentifier,
      @Param("operationType") String operationType,
      @Param("idempotencyKey") String idempotencyKey,
      @Param("requestHash") String requestHash
  );
}
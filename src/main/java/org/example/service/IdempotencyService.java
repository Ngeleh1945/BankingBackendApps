package org.example.service;

import java.util.Optional;
import org.example.dto.common.IdempotencyAcquisition;
import org.example.dto.response.TransactionResponse;
import org.example.entity.IdempotencyRecord;
import org.example.exception.IdempotencyConflictException;

/**
 * Service interface for managing idempotent request tracking and replay prevention.
 */
public interface IdempotencyService {

  /**
   * Finds an existing idempotency record for the given owner, operation type, and key.
   *
   * @param ownerIdentifier identifier of the account, user, or caller owning the request
   * @param operationType   type or name of the operation being performed
   * @param idempotencyKey  unique key provided by the client for the request
   * @return an {@link Optional} containing the matching {@link IdempotencyRecord},
   *                        or empty if none exists
   */
  Optional<IdempotencyRecord> findExistingRequest(
      String ownerIdentifier,
      String operationType,
      String idempotencyKey
  );

  /**
   * Creates and persists a new in-progress idempotency record for an incoming request.
   *
   * @param ownerIdentifier identifier of the account, user, or caller owning the request
   * @param operationType   type or name of the operation being performed
   * @param idempotencyKey  unique key provided by the client for the request
   * @param requestHash     hash of the request payload used to detect conflicting retries
   * @return the newly created {@link IdempotencyRecord}
   */
  IdempotencyRecord createRequest(
      String ownerIdentifier,
      String operationType,
      String idempotencyKey,
      String requestHash
  );

  /**
   * Marks an existing idempotency record as completed and stores the serialized response body.
   *
   * @param idempotencyRecord the {@link IdempotencyRecord} to update
   * @param responseBody serialized response payload to return on duplicate retries
   */
  void completeRequest(
      IdempotencyRecord idempotencyRecord,
      String responseBody
  );

  /**
   * Acquires an existing idempotency record or creates a new in-progress one for the request.
   *
   * @param ownerIdentifier identifier of the account, user, or caller owning the request
   * @param operationType   type or name of the operation being performed
   * @param idempotencyKey  unique key provided by the client for the request
   * @param requestHash     hash of the request payload used to detect conflicting retries
   * @return an {@link IdempotencyAcquisition} containing the record and creation status
   */
  IdempotencyAcquisition acquireRequest(
      String ownerIdentifier,
      String operationType,
      String idempotencyKey,
      String requestHash
  );

  /**
   * Acquires an idempotency record and validates it against the request hash.
   * Handles the complete idempotency workflow for cash withdrawal operations.
   *
   * @param ownerIdentifier identifier of the account, user, or caller owning the request
   * @param operationType   type or name of the operation being performed
   * @param idempotencyKey  unique key provided by the client for the request
   * @param requestHash     hash of the request payload used to detect conflicting retries
   * @return an {@link IdempotencyAcquisition} containing the record, creation status,
   *         and the deserialized response if the request was already completed
   * @throws IdempotencyConflictException if the idempotency key was used with a different request payload
   */
  IdempotencyAcquisition acquireAndValidateRequest(
      String ownerIdentifier,
      String operationType,
      String idempotencyKey,
      String requestHash
  ) throws IdempotencyConflictException;
}
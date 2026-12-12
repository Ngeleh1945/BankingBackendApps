
package org.example.service.implementation;

import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.example.dto.common.IdempotencyAcquisition;
import org.example.dto.response.TransactionResponse;
import org.example.entity.IdempotencyRecord;
import org.example.enums.IdempotencyStatus;
import org.example.exception.IdempotencyConflictException;
import org.example.repository.IdempotencyRepository;
import org.example.service.IdempotencyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

/**
 * Implementation of idempotency record management.
 * Handles request registration, retrieval, and completion.
 */
@Service
@RequiredArgsConstructor
public class IdempotencyServiceImpl implements IdempotencyService {

  private final IdempotencyRepository idempotencyRepository;
  private final ObjectMapper canonicalMapper;

  @Override
  @Transactional(readOnly = true)
  public Optional<IdempotencyRecord> findExistingRequest(
      String ownerIdentifier,
      String operationType,
      String idempotencyKey
  ) {
    return idempotencyRepository
        .findByOwnerIdentifierAndOperationTypeAndIdempotencyKey(
            ownerIdentifier,
            operationType,
            idempotencyKey
        );
  }

  @Override
  @Transactional
  public IdempotencyRecord createRequest(
      String ownerIdentifier,
      String operationType,
      String idempotencyKey,
      String requestHash
  ) {
    IdempotencyRecord idempotencyRecord = new IdempotencyRecord();

    idempotencyRecord.setOwnerIdentifier(ownerIdentifier);
    idempotencyRecord.setOperationType(operationType);
    idempotencyRecord.setIdempotencyKey(idempotencyKey);
    idempotencyRecord.setRequestHash(requestHash);
    idempotencyRecord.setStatus(IdempotencyStatus.IN_PROGRESS);

    return idempotencyRepository.saveAndFlush(idempotencyRecord);
  }

  @Override
  @Transactional
  public void completeRequest(
      IdempotencyRecord idempotencyRecord,
      String responseBody
  ) {
    idempotencyRecord.setResponseBody(responseBody);
    idempotencyRecord.setStatus(IdempotencyStatus.COMPLETED);

    idempotencyRepository.save(idempotencyRecord);
  }

  @Override
  @Transactional
  public IdempotencyAcquisition acquireRequest(
      String ownerIdentifier,
      String operationType,
      String idempotencyKey,
      String requestHash
  ) {
    String generatedId = UUID
        .randomUUID()
        .toString();

    idempotencyRepository.insertIfAbsent(
        generatedId,
        ownerIdentifier,
        operationType,
        idempotencyKey,
        requestHash
    );

    IdempotencyRecord idempotencyRecord = idempotencyRepository
        .findByScopeWithLock(
            ownerIdentifier,
            operationType,
            idempotencyKey
        )
        .orElseThrow(() -> new IllegalStateException(
            "Failed to acquire idempotency record"
        ));

    boolean newlyCreated = generatedId.equals(idempotencyRecord.getIdempotencyId());

    return new IdempotencyAcquisition(idempotencyRecord, newlyCreated, null);
  }

  @Override
  @Transactional
  public IdempotencyAcquisition acquireAndValidateRequest(
      String ownerIdentifier,
      String operationType,
      String idempotencyKey,
      String requestHash
  ) throws IdempotencyConflictException {
    IdempotencyRecord existingRecord = idempotencyRepository
        .findByScopeWithLock(ownerIdentifier, operationType, idempotencyKey)
        .orElse(null);

    if (existingRecord != null) {
      // Existing record found - validate hash and status
      if (!requestHash.equals(existingRecord.getRequestHash())) {
        throw new IdempotencyConflictException(
            "Idempotency key already used with a different request payload"
        );
      }

      if (existingRecord.getStatus() == IdempotencyStatus.COMPLETED) {
        // Deserialize the stored response
        TransactionResponse previousResponse = null;
        if (existingRecord.getResponseBody() != null) {
          try {
            previousResponse = canonicalMapper.readValue(
                existingRecord.getResponseBody(),
                TransactionResponse.class
            );
          } catch (Exception e) {
            throw new IllegalStateException(
                "Failed to deserialize stored idempotency response",
                e
            );
          }
        }
        return new IdempotencyAcquisition(existingRecord, false, previousResponse);
      }

      // IN_PROGRESS - another request with same key is being processed
      throw new IdempotencyConflictException(
          "Request with this idempotency key is already being processed"
      );
    }

    // No existing record - create new one
    String generatedId = UUID.randomUUID().toString();

    idempotencyRepository.insertIfAbsent(
        generatedId,
        ownerIdentifier,
        operationType,
        idempotencyKey,
        requestHash
    );

    IdempotencyRecord newRecord = idempotencyRepository
        .findByScopeWithLock(ownerIdentifier, operationType, idempotencyKey)
        .orElseThrow(() -> new IllegalStateException(
            "Failed to acquire newly created idempotency record"
        ));

    boolean newlyCreated = generatedId.equals(newRecord.getIdempotencyId());
    return new IdempotencyAcquisition(newRecord, newlyCreated, null);
  }
}
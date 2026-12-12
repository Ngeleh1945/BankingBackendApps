package org.example.dto.common;

import org.example.dto.response.TransactionResponse;
import org.example.entity.IdempotencyRecord;

/**
 * Result wrapper indicating the acquired {@link IdempotencyRecord}
 * and whether it was newly created.
 *
 * @param idempotencyRecord the existing or newly persisted {@link IdempotencyRecord}
 * @param newlyCreated      {@code true} if a new record was inserted for this request,
 *                          {@code false} if an existing one was found
 * @param previousResponse  the deserialized response from a previously completed request,
 *                          or {@code null} if the request is new or still in progress
 */
public record IdempotencyAcquisition(
    IdempotencyRecord idempotencyRecord,
    boolean newlyCreated,
    TransactionResponse previousResponse
) {}
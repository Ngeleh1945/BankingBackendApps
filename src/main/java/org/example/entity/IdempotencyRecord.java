package org.example.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.enums.IdempotencyStatus;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

/**
 * Entity representing an idempotency record for transaction requests.
 * Stores request identification, processing status, and previous response.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
    name = "idempotency_records",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_idempotency_scope",
            columnNames = {
                "owner_identifier",
                "operation_type",
                "idempotency_key"
            }
        )
    },
    indexes = {
        @Index(
            name = "idx_idempotency_created_at",
            columnList = "created_at"
        )
    }
)
public class IdempotencyRecord {

  @Id
  @Column(
      length = 36,
      nullable = false,
      updatable = false
  )
  private String idempotencyId = UUID.randomUUID().toString();

  @Column(
      length = 100,
      nullable = false
  )
  private String idempotencyKey;

  @Column(
      length = 100,
      nullable = false
  )
  private String ownerIdentifier;

  @Column(
      length = 50,
      nullable = false
  )
  private String operationType;

  @Column(
      length = 64,
      nullable = false
  )
  private String requestHash;

  @Enumerated(EnumType.STRING)
  @Column(
      length = 20,
      nullable = false
  )
  private IdempotencyStatus status;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(
      columnDefinition = "JSON"
  )
  private String responseBody;

  @CreationTimestamp
  @Column(
      nullable = false,
      updatable = false
  )
  private Instant createdAt;

  @UpdateTimestamp
  @Column(
      nullable = false
  )
  private Instant updatedAt;
}
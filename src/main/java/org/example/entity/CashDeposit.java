package org.example.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

/**
 * Represents a cash deposit transaction.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "cash_deposit")
public class CashDeposit {
  @Id
  @Column(length = 36, nullable = false)
  private String depositId = UUID.randomUUID().toString();

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(
      name = "transaction_id",
      referencedColumnName = "transaction_id",
      columnDefinition = "VARCHAR(39)",
      nullable = false,
      unique = true
  )
  private TransactionHistory transactionId;

  @Column(length = 35, nullable = false)
  private String depositorIdentityNumber;

  @Column(length = 255, nullable = false)
  private String depositorName;

  @Column(length = 50, nullable = false)
  private String depositSlipNumber;

  @Column(length = 100, nullable = false)
  private String branchName;

  @Column(length = 36, nullable = false)
  private String tellerId;

  @Column(length = 255, nullable = false)
  private String description;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;
}
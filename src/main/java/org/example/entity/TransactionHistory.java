package org.example.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

/**
 * Represents transaction history.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "transaction_history")
public class TransactionHistory {
  @Id
  @Column(name = "transaction_id", length = 50, nullable = false)
  private String transactionId;
  private String senderAccountNumber;
  private String senderBank;
  private String receiverAccountNumber;
  private String receiverBank;
  private BigDecimal amount;
  private String transactionType;
  private String status;
  @CreationTimestamp
  private Instant createdAt;
}

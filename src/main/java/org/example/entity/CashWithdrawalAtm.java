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
 * Entity representing a cash withdrawal executed through an ATM terminal.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "cash_withdrawal_atm")
public class CashWithdrawalAtm {

  @Id
  @Column(length = 36, nullable = false)
  private String withdrawalId = UUID.randomUUID().toString();

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(
      name = "transaction_id",
      referencedColumnName = "transaction_id",
      columnDefinition = "VARCHAR(39)",
      nullable = false,
      unique = true
  )
  private TransactionHistory transactionId;

  @Column(length = 36, nullable = false)
  private String atmId;

  @Column(length = 50, nullable = false)
  private String terminalId;

  @Column(length = 100, nullable = false)
  private String referenceNumber;

  @Column(length = 20, nullable = false)
  private String dispenseStatus;

  @CreationTimestamp
  @Column(nullable = false, updatable = false)
  private Instant createdAt;
}
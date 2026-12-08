package org.example.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/**
 * Represents employees account administration .
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(
    name = "employee_accounts",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_employee_accounts_username",
            columnNames = "username"
        )
    }
)
public class EmployeeAccount {
  @Id
  @Column(name = "employee_id", length = 50, nullable = false)
  private String employeeId;
  private String username;
  private String password;
  @Column(name = "role_id", length = 3, nullable = false)
  private String roleId;
  @CreationTimestamp
  private Instant createdAt;
  @UpdateTimestamp
  private Instant updatedAt;
}

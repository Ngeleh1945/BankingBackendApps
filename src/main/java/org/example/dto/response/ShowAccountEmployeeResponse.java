package org.example.dto.response;

import java.time.Instant;
import lombok.Builder;
import lombok.Getter;

/**
 *
 */
@Getter
@Builder
public class ShowAccountEmployeeResponse {
  private String employeeId;
  private String fullName;
  private String username;
  private String position;
  private String description;
  private Instant createdAt;
  private Instant updatedAt;
}

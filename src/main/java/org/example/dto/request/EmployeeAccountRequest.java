package org.example.dto.request;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class EmployeeAccountRequest {
  private String employeeId;
  private String username;
  private String password;
  private String roleId;
}

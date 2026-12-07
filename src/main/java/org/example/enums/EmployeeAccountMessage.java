package org.example.enums;

import lombok.Getter;

/**
 * Messages and formatting templates for employee account operations.
 */
@Getter
public enum EmployeeAccountMessage {
  USERNAME_ALREADY_EXISTS("Account with username %s is already registered"),
  EMPLOYEE_ALREADY_HAS_ACCOUNT("Employee with ID %s already has an account"),
  UPDATE_ROLE_SUCCESS("Employee account role updated successfully"),
  REGISTER_SUCCESS("Account with username %s has been successfully registered"),
  UNAUTHORIZED_ACTION("You do not have permission to %s this account");

  private final String desc;

  EmployeeAccountMessage(String desc) {
    this.desc = desc;
  }

  /**
   * Formats the message description template using the provided arguments.
   *
   * @param args the arguments referenced by the format specifiers in the description
   * @return the formatted message string
   */
  public String format(Object... args) {
    return String.format(desc, args);
  }
}

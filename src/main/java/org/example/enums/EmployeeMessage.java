package org.example.enums;

import lombok.Getter;

/**
 * Messages and formatting templates for employee validation and registration operations.
 */
@Getter
public enum EmployeeMessage {
  ALREADY_EXIST("Employee with ID %s is already registered"),
  NOT_FOUND("Employee with ID %s is not found"),
  CANNOT_NULL("Employee data or ID cannot be empty"),
  ADD_SUCCESS("Employee has been successfully added");

  private final String desc;

  EmployeeMessage(String desc) {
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
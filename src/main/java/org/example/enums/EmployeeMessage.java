package org.example.enums;

import lombok.Getter;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * Enum representing different messages related to employee operations.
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
   * Formats the message with the provided arguments.
   *
   * @param args Arguments to be formatted into the message
   * @return Formatted message string
   */
  @Contract(pure = true)
  public @NotNull String format(Object... args) {
    return String.format(desc, args);
  }
}
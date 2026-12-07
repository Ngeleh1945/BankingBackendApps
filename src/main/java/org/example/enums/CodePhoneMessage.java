package org.example.enums;

import lombok.Getter;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * Messages and formatting templates for code phones operations.
 */
@Getter
public enum CodePhoneMessage {
  ADD_SUCCESS("Code Phone has been successfully added"),
  ALREADY_EXIST("Iso code %s is already registered"),
  ISOCODE_NOT_FOUND("Iso code %s cannot be found"),
  RETRIEVE_SUCCESS("Code phone successfully retrieved"),
  UPDATE_SUCCESSFULL("Code phone updated successfully");

  private final String desc;

  CodePhoneMessage(String desc) {
    this.desc = desc;
  }

  /**
   * Formats the message description template using the provided arguments.
   *
   * @param args the arguments referenced by the format specifiers in the description
   * @return the formatted message string
   */
  @Contract(pure = true)
  public @NotNull String format(Object... args) {
    return String.format(desc, args);
  }
}

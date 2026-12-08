package org.example.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * Message templates related to customer operations.
 */
@Getter
@RequiredArgsConstructor
public enum CustomerMessage {
  ALREADY_EXIST("NIK %s is already registered");

  private final String desc;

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

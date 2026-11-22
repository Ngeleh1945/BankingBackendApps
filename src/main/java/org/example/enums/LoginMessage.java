package org.example.enums;

import lombok.Getter;

/**
 * Messages and formatting templates for authentication and session lifecycle outcomes.
 */
@Getter
public enum LoginMessage {
  ACCOUNT_NOTFOUND("Login failed: account not registered"),
  WRONGPASSWORD("Login failed: incorrect password"),
  LOGINSUCCESS("Login success: welcome "),
  INVALIDSESSION("Access denied: invalid login session!"),
  ACCOUNTWITHEMPLOYEEID_NOT_FOUND("Account not found: employee account with ID %s not found!"),
  SESSIONACTIVE("Login failed: session is active and currently used by another device!");

  private final String desc;

  LoginMessage(String desc) {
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
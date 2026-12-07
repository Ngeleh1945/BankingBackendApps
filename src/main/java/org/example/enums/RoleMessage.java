package org.example.enums;

import lombok.Getter;

/**
 * Messages representing outcomes for role validation, creation, and retrieval operations.
 */
@Getter
public enum RoleMessage {
  DESCRIPTIONALREADYEXIST("Failed to add: Role description already exists"),
  ID_NOT_FOUND("Role with role id %s is not found"),
  NOT_FOUND("Role with description %s is not found"),
  ADD_SUCCESSFULL("Success to add: Role account added successfully"),
  RETRIEVE_SUCCESS("Roles successfully retrieved"),
  UPDATE_SUCCESSFULL("Role account updated successfully");

  private final String desc;

  RoleMessage(String desc) {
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

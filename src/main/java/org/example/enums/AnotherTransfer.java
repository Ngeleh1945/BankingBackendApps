package org.example.enums;

import lombok.Getter;

/**
 * Constants representing sender/receiver labels and descriptions for transfer operations.
 */
@Getter
public enum AnotherTransfer {
  SENDERORRECEIVER("CASH"),
  SENDERORRECEIVERDESC("-");

  private final String desc;

  AnotherTransfer(String desc) {
    this.desc = desc;
  }
}

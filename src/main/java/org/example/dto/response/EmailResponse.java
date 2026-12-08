package org.example.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Response payload containing email validation and risk assessment flags.
 *
 * @param email        evaluated email address
 * @param freeProvider whether the email belongs to a free email provider
 * @param spam         whether the email is flagged as spam
 * @param scam         whether the email is flagged as scam
 * @param disposable   whether the email uses a disposable address
 */
public record EmailResponse(
    String email,

    @JsonProperty("free_provider")
    boolean freeProvider,

    boolean spam,
    boolean scam,
    boolean disposable
) {

  /**
   * Checks whether the email is considered risky based on spam, scam,
   * or disposable flags.
   *
   * @return true if any risk flag is enabled, otherwise false
   */
  public boolean isRisky() {
    return spam || scam || disposable;
  }
}
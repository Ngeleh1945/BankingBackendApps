package org.example.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents the response payload returned by the Email Validation API.
 *
 * <p>Boolean wrapper types are used instead of primitive boolean types to
 * distinguish between an explicit {@code false} value and a missing or
 * unmapped JSON property represented by {@code null}.</p>
 *
 * @param email        the email address evaluated by the API
 * @param freeProvider whether the email belongs to a free email provider
 * @param spam         whether the email address is flagged as spam
 * @param scam         whether the email address is flagged as a scam
 * @param disposable   whether the email address belongs to a disposable
 *                     email service
 */
public record EmailResponse(

    String email,

    @JsonProperty("free_provider")
    Boolean freeProvider,

    Boolean spam,

    Boolean scam,

    Boolean disposable

) {

  /**
   * Determines whether the evaluated email address has any risk indicators.
   *
   * <p>An email address is considered risky if at least one of the following
   * indicators is explicitly {@code true}:</p>
   *
   * <ul>
   *   <li>Spam detection</li>
   *   <li>Scam detection</li>
   *   <li>Disposable email detection</li>
   * </ul>
   *
   * <p>Null values are not treated as positive risk indicators. Therefore,
   * this method should only be used after verifying that the API response
   * is complete through {@link #isComplete()}.</p>
   *
   * @return {@code true} if at least one risk indicator is enabled;
   *         {@code false} otherwise
   */
  public boolean isRisky() {
    return Boolean.TRUE.equals(spam)
        || Boolean.TRUE.equals(scam)
        || Boolean.TRUE.equals(disposable);
  }

  /**
   * Checks whether all required fields in the API response are available.
   *
   * <p>This validation helps detect incomplete or incorrectly mapped API
   * responses. A response is considered complete only when the email address
   * and all four classification indicators are not {@code null}.</p>
   *
   * <p>This method does not verify whether the email mailbox actually exists
   * or can receive messages.</p>
   *
   * @return {@code true} if all required response fields are present;
   *         {@code false} if at least one required field is missing
   */
  public boolean isComplete() {
    return email != null
        && freeProvider != null
        && spam != null
        && scam != null
        && disposable != null;
  }
}
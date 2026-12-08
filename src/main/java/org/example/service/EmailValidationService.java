package org.example.service;

import org.example.dto.response.EmailResponse;

/**
 * Service interface for validating email addresses and assessing potential risk flags.
 */
public interface EmailValidationService {

  /**
   * Checks the given email address and returns its validation and risk evaluation details.
   *
   * @param email the email address to validate
   * @return the evaluation result as an {@link EmailResponse}
   */
  EmailResponse validateEmail(String email);
}
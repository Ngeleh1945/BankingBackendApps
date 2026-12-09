package org.example.service;


/**
 * Service interface for validating email addresses and assessing potential risk flags.
 */
public interface EmailValidationService {

  /**
   * Checks the given email address and returns its validation and risk evaluation details.
   *
   * @param email the email address to validate
   */
  void validateEmail(String email);
}
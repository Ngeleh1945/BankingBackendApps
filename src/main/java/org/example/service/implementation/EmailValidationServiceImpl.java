package org.example.service.implementation;

import lombok.RequiredArgsConstructor;
import org.example.dto.response.EmailResponse;
import org.example.enums.CustomerMessage;
import org.example.service.EmailValidationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/**
 * Service implementation for validating email addresses against the Email Validation API.
 */
@Service
@RequiredArgsConstructor
public class EmailValidationServiceImpl implements EmailValidationService {

  private final RestClient.Builder restClientBuilder;

  @Value("${antideo.api.base-url}")
  private String baseUrl;

  @Value("${antideo.api.key:}")
  private String apiKey;

  /**
   * Validates an email address using the Antideo Email Validation API.
   *
   * @param email the email address to be evaluated
   * @throws IllegalStateException if the API key is missing, the API request
   *                               fails, or the response body is empty
   */
  @Override
  public void validateEmail(String email) {
    if (apiKey == null || apiKey.isBlank()
        || baseUrl == null || baseUrl.isBlank()) {
      throw new IllegalStateException(
          CustomerMessage.EMAIL_VALIDATION_UNAVAILABLE.getDesc()
      );
    }

    try {
      EmailResponse response = restClientBuilder
          .baseUrl(baseUrl)
          .build()
          .get()
          .uri("/email/{email}", email)
          .header("apiKey", apiKey)
          .retrieve()
          .body(EmailResponse.class);

      if (response == null || !response.isComplete()) {
        throw new IllegalStateException(
            CustomerMessage.EMAIL_VALIDATION_UNAVAILABLE.getDesc()
        );
      }

      if (response.isRisky()) {
        throw new IllegalStateException(
            CustomerMessage.EMAIL_RISKY.getDesc()
        );
      }

    } catch (IllegalStateException exception) {
      throw exception;
    } catch (Exception _) {
      throw new IllegalStateException(
          CustomerMessage.EMAIL_VALIDATION_UNAVAILABLE.getDesc()
      );
    }
  }
}
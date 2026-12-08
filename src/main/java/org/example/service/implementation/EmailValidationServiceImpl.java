package org.example.service.implementation;

import lombok.RequiredArgsConstructor;
import org.example.dto.response.EmailResponse;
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

  @Override
  public EmailResponse validateEmail(String email) {

    if (apiKey.isBlank()) {
      throw new IllegalStateException(
          "Email Validation API key has not been configured."
      );
    }

    RestClient restClient = restClientBuilder
        .baseUrl(baseUrl)
        .build();

    return restClient.get()
        .uri(uriBuilder -> uriBuilder
            .path("/email/{email}")
            .build(email)
        )
        .header("apiKey", apiKey)
        .retrieve()
        .body(EmailResponse.class);
  }
}
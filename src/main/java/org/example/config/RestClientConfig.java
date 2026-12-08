package org.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Configuration class providing HTTP client beans for external API calls.
 */
@Configuration
public class RestClientConfig {

  /**
   * Creates a {@link RestClient.Builder} bean for building configured {@link RestClient} instances.
   *
   * @return a new {@link RestClient.Builder} instance
   */
  @Bean
  public RestClient.Builder restClientBuilder() {
    return RestClient.builder();
  }
}
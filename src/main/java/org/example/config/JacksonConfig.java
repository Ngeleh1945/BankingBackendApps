package org.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Configuration class providing a deterministic Jackson {@link ObjectMapper} bean
 * for canonical JSON serialization.
 */
@Configuration
public class JacksonConfig {

  /**
   * Creates an {@link ObjectMapper} configured to sort object properties alphabetically
   * and order map entries by keys for consistent serialization output.
   *
   * @return a configured {@link ObjectMapper} instance
   */
  @Bean
  public ObjectMapper canonicalMapper() {
    return JsonMapper
        .builder()
        .enable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
        .enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS)
        .build();
  }
}
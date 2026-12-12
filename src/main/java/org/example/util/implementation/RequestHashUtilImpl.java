package org.example.util.implementation;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import lombok.RequiredArgsConstructor;
import org.example.util.RequestHashUtil;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

/**
 * Generates a deterministic SHA-256 hash of a request payload, so two requests with the same
 * content always produce the same hash regardless of property or map entry order.
 */
@Component
@RequiredArgsConstructor
public class RequestHashUtilImpl implements RequestHashUtil {

  private static final String HASH_ALGORITHM = "SHA-256";

  private final ObjectMapper canonicalMapper;


  /**
   * Generates a deterministic SHA-256 hash of a request payload.
   *
   * @param requestPayload request payload to hash
   * @return hexadecimal SHA-256 hash
   */
  @Override
  public String generateHash(Object requestPayload) {
    if (requestPayload == null) {
      throw new IllegalArgumentException(
          "Request payload cannot be null"
      );
    }

    try {
      String serializedPayload =
          canonicalMapper.writeValueAsString(requestPayload);

      MessageDigest digest =
          MessageDigest.getInstance(HASH_ALGORITHM);

      byte[] hashBytes = digest.digest(
          serializedPayload.getBytes(StandardCharsets.UTF_8)
      );

      return HexFormat.of().formatHex(hashBytes);

    } catch (JacksonException | NoSuchAlgorithmException exception) {
      throw new IllegalStateException(
          "Failed to generate request hash",
          exception
      );
    }
  }

  @Override
  public String serialize(Object object) {
    if (object == null) {
      throw new IllegalArgumentException("Object to serialize cannot be null");
    }

    try {
      return canonicalMapper.writeValueAsString(object);
    } catch (JacksonException exception) {
      throw new IllegalStateException(
          "Failed to serialize object",
          exception
      );
    }
  }
}
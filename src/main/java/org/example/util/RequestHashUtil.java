package org.example.util;

/**
 * Utility interface for generating SHA-256 hashes
 * from request payloads.
 */
public interface RequestHashUtil {

  /**
   * Generates an SHA-256 hash from the given request payload.
   *
   * @param requestPayload request object to be hashed
   * @return hexadecimal SHA-256 hash
   */
  String generateHash(Object requestPayload);

  /**
   * Serializes an object to JSON using the canonical mapper.
   *
   * @param object object to serialize
   * @return JSON string
   */
  String serialize(Object object);
}
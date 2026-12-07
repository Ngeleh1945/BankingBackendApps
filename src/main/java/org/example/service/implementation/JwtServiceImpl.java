
package org.example.service.implementation;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import org.example.service.JwtService;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Service responsible for generating and validating JWT tokens.
 * Uses Nimbus JOSE + JWT with HMAC signing.
 */
@Service
public class JwtServiceImpl implements JwtService {

  private static final Duration TOKEN_VALIDITY =
      Duration.ofMinutes(30);

  private static final String SESSION_ID_CLAIM = "sid";

  @Value("${jwt.secret}")
  private String secretKey;

  /**
   * Retrieves the JWT signing key as UTF-8 bytes.
   *
   * @return the signing key bytes
   */
  private byte @NonNull [] getSecretKeyBytes() {
    byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);

    if (keyBytes.length < 32) {
      throw new IllegalStateException(
          "JWT secret must be at least 32 bytes for HS256."
      );
    }

    return keyBytes;
  }

  /**
   * Determines the HMAC algorithm based on the signing key length.
   *
   * @return the selected JWS algorithm
   */
  private JWSAlgorithm getSigningAlgorithm() {
    int keyLength = getSecretKeyBytes().length;

    if (keyLength >= 64) {
      return JWSAlgorithm.HS512;
    }

    if (keyLength >= 48) {
      return JWSAlgorithm.HS384;
    }

    return JWSAlgorithm.HS256;
  }

  /**
   * Generates a signed JWT containing employee and session information.
   *
   * @param employeeId the employee identifier
   * @param sessionId the active session identifier
   * @return the serialized JWT
   */
  @Override
  public String generateToken(String employeeId, String sessionId) {
    try {
      Instant now = Instant.now();
      Instant expirationTime = now.plus(TOKEN_VALIDITY);

      Map<String, Object> claims = new HashMap<>();
      claims.put("sub", employeeId);
      claims.put(SESSION_ID_CLAIM, sessionId);
      claims.put("iat", now.getEpochSecond());
      claims.put("exp", expirationTime.getEpochSecond());

      JWSObject jwsObject = new JWSObject(
          new JWSHeader(getSigningAlgorithm()),
          new Payload(claims)
      );

      jwsObject.sign(new MACSigner(getSecretKeyBytes()));

      return jwsObject.serialize();

    } catch (JOSEException exception) {
      throw new IllegalStateException(
          "Failed to generate JWT.",
          exception
      );
    }
  }

  /**
   * Extracts the employee ID from a validated JWT.
   *
   * @param token the JWT to validate
   * @return the employee identifier
   */
  @Override
  public String extractUsernameFromToken(String token) {
    Map<String, Object> claims = extractClaims(token);

    Object subject = claims.get("sub");

    if (!(subject instanceof String)) {
      throw new IllegalArgumentException(
          "Invalid JWT subject claim."
      );
    }

    return (String) subject;
  }

  /**
   * Extracts the session ID from a validated JWT.
   *
   * @param token the JWT to validate
   * @return the session identifier
   */
  @Override
  public String extractSessionIdFromToken(String token) {
    Map<String, Object> claims = extractClaims(token);

    Object sessionId = claims.get(SESSION_ID_CLAIM);

    if (!(sessionId instanceof String)) {
      throw new IllegalArgumentException(
          "Invalid JWT session ID claim."
      );
    }

    return (String) sessionId;
  }

  /**
   * Parses and validates the JWT signature and expiration time.
   *
   * @param token the JWT to validate
   * @return the validated JWT claims
   */
  private @NonNull Map<String, Object> extractClaims(String token) {
    try {
      JWSObject jwsObject = JWSObject.parse(token);

      if (!jwsObject.getHeader().getAlgorithm()
          .equals(getSigningAlgorithm())) {
        throw new IllegalArgumentException(
            "Unexpected JWT signing algorithm."
        );
      }

      boolean signatureValid = jwsObject.verify(
          new MACVerifier(getSecretKeyBytes())
      );

      if (!signatureValid) {
        throw new IllegalArgumentException(
            "Invalid JWT signature."
        );
      }

      Map<String, Object> claims = jwsObject.getPayload()
          .toJSONObject();

      Object expirationClaim = claims.get("exp");

      if (!(expirationClaim instanceof Number)) {
        throw new IllegalArgumentException(
            "JWT expiration time is missing or invalid."
        );
      }

      Instant expirationTime = Instant.ofEpochSecond(
          ((Number) expirationClaim).longValue()
      );

      if (!expirationTime.isAfter(Instant.now())) {
        throw new IllegalArgumentException(
            "JWT has expired."
        );
      }

      return claims;

    } catch (ParseException | JOSEException exception) {
      throw new IllegalArgumentException(
          "Invalid JWT token.",
          exception
      );
    } catch (ArithmeticException | java.time.DateTimeException exception) {
      throw new IllegalArgumentException(
          "Invalid JWT timestamp.",
          exception
      );
    }
  }
}

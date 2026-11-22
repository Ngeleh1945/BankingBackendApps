package org.example.service.jwt;

/**
 * Service interface for generating and parsing JSON Web Tokens (JWT) used in authentication.
 */
public interface JwtService {

  /**
   * Generates a JWT token for the authenticated employee and active session.
   *
   * @param username  the username for which the token is generated
   * @param sessionId the session identifier associated with the token
   * @return the generated JWT token string
   */
  String generateToken(String username, String sessionId);

  /**
   * Extracts the username from a given JWT token.
   *
   * @param token the JWT token string
   * @return the username extracted from the token claims
   */
  String extractUsernameFromToken(String token);

  /**
   * Extracts the session identifier from a given JWT token.
   *
   * @param token the JWT token string
   * @return the session identifier extracted from the token claims
   */
  String extractSessionIdFromToken(String token);
}
package org.example.util;

import org.springframework.security.core.Authentication;

/**
 * Interface utility for retrieving authenticated employee information.
 */
public interface AuthenticationUtil {
  /**
   * Retrieves the employee ID of the authenticated user.
   *
   * @param authentication current authentication
   * @return authenticated employee ID
   */
  String getAuthenticatedEmployeeId(Authentication authentication);
}

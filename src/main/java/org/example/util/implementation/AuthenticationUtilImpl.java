package org.example.util.implementation;

import lombok.RequiredArgsConstructor;
import org.example.entity.EmployeeAccount;
import org.example.repository.EmployeeAccountRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Utility for retrieving authenticated employee information.
 */
@Component
@RequiredArgsConstructor
public class AuthenticationUtilImpl {

  private final EmployeeAccountRepository employeeAccountRepository;

  /**
   * Retrieves the employee ID of the authenticated user.
   *
   * @param authentication current authentication
   * @return authenticated employee ID
   */
  public String getAuthenticatedEmployeeId(Authentication authentication) {
    if (authentication == null || !authentication.isAuthenticated()) {
      throw new IllegalStateException("User is not authenticated");
    }

    EmployeeAccount employeeAccount = employeeAccountRepository
        .findByUsername(authentication.getName())
        .orElseThrow(() -> new IllegalArgumentException(
            "Employee account not found"
        ));

    return employeeAccount.getEmployeeId();
  }
}
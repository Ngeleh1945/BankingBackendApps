package org.example.util.implementation;

import lombok.RequiredArgsConstructor;
import org.example.entity.EmployeeAccount;
import org.example.repository.EmployeeAccountRepository;
import org.example.util.AuthenticationUtil;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Implementation utility for retrieving authenticated employee information.
 */
@Component
@RequiredArgsConstructor
public class AuthenticationUtilImpl implements AuthenticationUtil {

  private final EmployeeAccountRepository employeeAccountRepository;

  @Override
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
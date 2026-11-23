package org.example.service.authorization;

import org.example.model.employee.EmployeeAccount;
import org.springframework.security.core.Authentication;

/**
 * Service interface for validating authorization permissions and account session states.
 */
public interface AuthorizationValidatorService {

  /**
   * Validates whether the authenticated user has sufficient role permissions for the given action.
   *
   * @param authentication the current authentication context containing granted authorities
   * @param action         the action being performed (e.g., register, modify, delete)
   */
  void validateRolePermission(Authentication authentication, String action);

  /**
   * Validates that the target employee account does not have an active session in use.
   *
   * @param account the employee account being checked
   * @param action  the action being attempted on the account
   */
  void validateAccountNotInUse(EmployeeAccount account, String action, String parameter);
}
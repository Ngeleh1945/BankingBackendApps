package org.example.service;

import org.example.entity.EmployeeAccount;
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
   * Validates whether the authenticated user has permission to perform the specified
   * transaction action. Access is restricted exclusively to users with the Super Admin
   * or Admin Teller role.
   *
   * @param authentication the current authentication context containing user credentials and
   *                       granted authorities
   * @param action the transaction action being requested
   */
  void validateTellerPermission(Authentication authentication, String action);

  /**
   * Validates whether the authenticated user has permission to perform the specified
   * human resource action.
   *
   * @param authentication the current authentication context containing granted authorities
   * @param action         the human resource action being requested
   */
  void ValidationHumanResource(Authentication authentication, String action);
  /**
   * Validates that the target employee account does not have an active session in use.
   *
   * @param account the employee account being checked
   * @param action  the action being attempted on the account
   */
  void validateAccountNotInUse(EmployeeAccount account, String action, String parameter);
}
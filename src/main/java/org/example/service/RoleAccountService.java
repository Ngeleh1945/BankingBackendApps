package org.example.service;

import java.util.List;
import java.util.Optional;
import org.example.dto.request.RoleRequest;
import org.example.dto.response.RoleResponse;
import org.example.entity.RoleAccount;
import org.springframework.security.core.Authentication;

/**
 * Service interface for managing {@link RoleAccount} business operations.
 * Handles creation, retrieval, and deletion of system roles used for user authorization.
 */
public interface RoleAccountService {
  /**
   * Registers a new role account into the system.
   *
   * @param request the {@link RoleAccount} entity containing the new role details
   * @return the persisted {@link RoleAccount} entity
   */
  RoleAccount addRole(String request, Authentication authentication);

  /**
   * Retrieves a comprehensive list of all available role accounts in the system.
   *
   * @return a list of {@link RoleAccount} entities
   */
  List<RoleAccount> getAllRole();

  /**
   * Retrieves role account data associated with the given employee identifier.
   *
   * @param employeeId the identifier of the employee whose role data is requested
   * @return an {@link Optional} containing the matching {@link RoleAccount}, or empty if not found
   */
  Optional<RoleAccount> getRoleDataById(String employeeId);

  /**
   * Updates an existing role account based on its identifier and request payload.
   *
   * @param roleId         the unique identifier of the role to update
   * @param request        the payload containing updated role details
   * @param authentication the current authentication context of the requester
   * @return the updated {@link RoleResponse}
   */
  RoleResponse updateRole(String roleId, RoleRequest request, Authentication authentication);

  /**
   * Deletes an existing role account based on its unique role identifier.
   *
   * @param roleId         the unique identifier of the role to be deleted
   * @param authentication the current authentication context of the requester
   */
  void deleteRole(String roleId, Authentication authentication);
}

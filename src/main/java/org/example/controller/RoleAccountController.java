package org.example.controller;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.dto.request.RoleRequest;
import org.example.dto.response.RoleResponse;
import org.example.dto.common.ApiResponse;
import org.example.enums.RoleMessage;
import org.example.entity.RoleAccount;
import org.example.service.RoleAccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller for managing role accounts.
 */
@RestController
@RequestMapping("/api/role-account")
@RequiredArgsConstructor
public class RoleAccountController {
  private final RoleAccountService service;

  /**
   * Registers a new role account into the system.
   *
   * @param request the description of the role to be added
   * @return a {@link ResponseEntity} containing the standard {@link ApiResponse}
   *      with the created {@link RoleAccount}
   */
  @PostMapping("/add")
  public ResponseEntity<ApiResponse<RoleAccount>> addRole(
      Authentication authentication, @RequestBody RoleRequest request) {
    RoleAccount response = service.addRole(request.getDescription(), authentication);

    ApiResponse<RoleAccount> apiResponse = ApiResponse
        .<RoleAccount>builder()
        .success(true)
        .message(RoleMessage.ADD_SUCCESSFULL.getDesc())
        .data(response)
        .build();

    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(apiResponse);
  }

  /**
   * Retrieves all registered role accounts in the system.
   *
   * @return a {@link ResponseEntity} containing an {@link ApiResponse}
   *      with the list of role accounts
   */
  @GetMapping
  public ResponseEntity<ApiResponse<List<RoleAccount>>> showAllRole() {
    List<RoleAccount> response = service.getAllRole();

    ApiResponse<List<RoleAccount>> apiResponse = ApiResponse
        .<List<RoleAccount>>builder()
        .success(true)
        .message(RoleMessage.RETRIEVE_SUCCESS.getDesc())
        .data(response)
        .build();

    return ResponseEntity.ok(apiResponse);
  }

  /**
   * Updates an existing role account based on its identifier and request payload.
   *
   * @param roleId         the unique identifier of the role to update
   * @param request        the payload containing updated role details
   * @param authentication the current authentication context of the requester
   * @return a {@link ResponseEntity} containing an {@link ApiResponse} with the updated role data
   */
  @PutMapping("/{roleId}")
  public ResponseEntity<ApiResponse<RoleResponse>> updateRole(
      @PathVariable String roleId,
      @RequestBody @Valid RoleRequest request,
      Authentication authentication) {

    RoleResponse role = service.updateRole(roleId, request, authentication);

    ApiResponse<RoleResponse> apiResponse = ApiResponse.<RoleResponse>builder()
        .success(true)
        .message(RoleMessage.UPDATE_SUCCESSFULL.getDesc())
        .data(role)
        .build();

    return ResponseEntity.ok(apiResponse);
  }

  /**
   * Deletes an existing role account based on its unique role identifier.
   *
   * @param roleId         the unique identifier of the role to be deleted
   * @param authentication the current authentication context of the requester
   */
  @DeleteMapping("/{roleId}")
  public ResponseEntity<Void> deleteRole(
      @PathVariable String roleId, Authentication authentication) {

    service.deleteRole(roleId, authentication);

    return ResponseEntity.noContent().build();
  }
}

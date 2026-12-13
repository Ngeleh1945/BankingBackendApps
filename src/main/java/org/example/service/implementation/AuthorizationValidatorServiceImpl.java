package org.example.service.implementation;

import lombok.RequiredArgsConstructor;
import org.example.entity.EmployeeAccount;
import org.example.enums.AccountMessage;
import org.example.service.AuthorizationValidatorService;
import org.example.service.RedisSessionService;
import org.jetbrains.annotations.NotNull;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

/**
 * Service implementation for validating authorization permissions and account session states.
 */
@Service
@RequiredArgsConstructor
public class AuthorizationValidatorServiceImpl implements AuthorizationValidatorService {
  private final RedisSessionService redisSessionService;

  @Override
  public void validateRolePermission(@NotNull Authentication authentication, String action) {
    boolean hasPermission = authentication
        .getAuthorities()
        .stream()
        .map(GrantedAuthority::getAuthority)
        .anyMatch(authority ->
            "Admin CS".equals(authority) || "Super Admin".equals(authority)
        );

    if (!hasPermission) {
      throw new AccessDeniedException(AccountMessage.UNAUTHORIZED_ACTION.getDesc());
    }
  }

  @Override
  public void validateTellerPermission(@NotNull Authentication authentication, String action) {
    boolean hasPermission = authentication
        .getAuthorities()
        .stream()
        .map(GrantedAuthority::getAuthority)
        .anyMatch(authority ->
            "Super Admin".equals(authority) || "Admin Teller".equals(authority)
        );

    if (!hasPermission) {
      throw new AccessDeniedException(AccountMessage.UNAUTHORIZED_ACTION.getDesc());
    }
  }

  @Override
  public void ValidationHumanResource(Authentication authentication, String action) {
    boolean hasPermission = authentication
        .getAuthorities()
        .stream()
        .map(GrantedAuthority::getAuthority)
        .anyMatch(authority ->
            "Super Admin".equals(authority) || "Human Resource".equals(authority)
        );

    if (!hasPermission) {
      throw new AccessDeniedException(AccountMessage.UNAUTHORIZED_ACTION.getDesc());
    }
  }

  @Override
  public void validateAccountNotInUse(
      @NotNull EmployeeAccount account, String action, String parameter
  ) {
    if (redisSessionService.hasActiveSession(account.getUsername())) {
      throw new IllegalStateException(
          "Cannot " + action + " " + parameter + " because it's currently in use"
      );
    }
  }
}
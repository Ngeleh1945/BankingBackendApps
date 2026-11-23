package org.example.service.authorization.implementation;

import lombok.RequiredArgsConstructor;
import org.example.enums.EmployeeAccountMessage;
import org.example.model.employee.EmployeeAccount;
import org.example.service.authorization.AuthorizationValidatorService;
import org.example.service.session.RedisSessionService;
import org.jetbrains.annotations.NotNull;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Service implementation for validating authorization permissions and account session states.
 */
@Service
@RequiredArgsConstructor
public class AuthorizationValidationServiceImpl implements AuthorizationValidatorService {
  private final RedisSessionService redisSessionService;

  @Override
  public void validateRolePermission(@NotNull Authentication authentication, String action) {
    boolean hasPermission = authentication.getAuthorities().stream()
        .anyMatch(grantedAuthority ->
            grantedAuthority.getAuthority().equals("Admin")
                || grantedAuthority.getAuthority().equals("Super Admin")
        );

    if (!hasPermission) {
      throw new AccessDeniedException(EmployeeAccountMessage.UNAUTHORIZED_ACTION.getDesc());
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

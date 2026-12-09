package org.example.service.implementation;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.example.dto.request.EmployeeAccountRequest;
import org.example.dto.request.RegisterRequest;
import org.example.dto.response.LoginResult;
import org.example.dto.response.RegisterResponse;
import org.example.dto.response.ShowAccountEmployeeResponse;
import org.example.entity.EmployeeAccount;
import org.example.enums.AccountMessage;
import org.example.enums.LoginMessage;
import org.example.repository.EmployeeAccountRepository;
import org.example.repository.RoleAccountRepository;
import org.example.service.AuthEmployeeService;
import org.example.service.AuthorizationValidatorService;
import org.example.service.JwtService;
import org.example.service.RedisSessionService;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Service implementation for managing employee authentication and account operations.
 */
@Service
@RequiredArgsConstructor
public class AuthEmployeeServiceImpl implements AuthEmployeeService {
  private final EmployeeAccountRepository authRepository;
  private final RoleAccountRepository roleAccountRepository;
  private final JwtService jwtService;
  private final PasswordEncoder passwordEncoder;
  private final RedisSessionService redisSessionService;
  private final AuthorizationValidatorService authorizationValidatorService;

  @Value("${app.security.cookie.secure:false}")
  private boolean isCookieSecure;

  @Override
  @Transactional
  public RegisterResponse registerEmployeesAccount(
      @NotNull RegisterRequest request,
      Authentication authentication) {

    authorizationValidatorService.validateRolePermission(authentication, "register");

    if (authRepository.existsById(request.getEmployeeId())) {
      throw new IllegalStateException(
          AccountMessage.EMPLOYEE_ALREADY_HAS_ACCOUNT.format(request.getEmployeeId()
          ));
    }

    if (authRepository.existsByUsername(request.getUsername())) {
      throw new IllegalStateException(
          AccountMessage.USERNAME_ALREADY_EXISTS.format(request.getUsername()
          ));
    }

    String hashedPassword = passwordEncoder.encode(request.getPassword());

    EmployeeAccount employeeAccount = new EmployeeAccount();
    employeeAccount.setEmployeeId(request.getEmployeeId());
    employeeAccount.setUsername(request.getUsername());
    employeeAccount.setPassword(hashedPassword);
    employeeAccount.setRoleId(request.getRoleId());
    authRepository.save(employeeAccount);

    return RegisterResponse
        .builder()
        .employeeId(employeeAccount.getEmployeeId())
        .username(employeeAccount.getUsername())
        .roleId(employeeAccount.getRoleId())
        .build();
  }

  @Override
  public LoginResult adminLogin(String username, String password) {

    EmployeeAccount user = authRepository
        .findByUsername(username)
        .orElseThrow(() -> new BadCredentialsException(
            LoginMessage.ACCOUNT_NOTFOUND.getDesc()
        ));

    boolean valid = passwordEncoder.matches(password, user.getPassword());

    if (!valid) {
      throw new BadCredentialsException(
          LoginMessage.WRONGPASSWORD.getDesc()
      );
    }

    String sessionId = UUID
        .randomUUID()
        .toString();

    String token = jwtService.generateToken(username, sessionId);

    boolean sessionCreated = redisSessionService.createSession(username, sessionId);

    if (!sessionCreated) {
      throw new IllegalStateException(LoginMessage.SESSIONACTIVE.getDesc());
    }

    return new LoginResult(username, token);
  }

  @Override
  public List<ShowAccountEmployeeResponse> showAccounts() {
    return authRepository
        .findEmployeeAccounts();
  }

  @Override
  public EmployeeAccount getAccountById(String employeeId) {
    return authRepository
        .findById(employeeId)
        .orElseThrow(() ->
            new IllegalArgumentException(
                LoginMessage.ACCOUNTWITHEMPLOYEEID_NOT_FOUND.format(employeeId)
            )
        );
  }

  @Override
  @Transactional
  public EmployeeAccount updateRole(
      String employeeId,
      @NotNull EmployeeAccountRequest request,
      @NotNull Authentication authentication
  ) {
    EmployeeAccount account = authRepository
        .findById(employeeId)
        .orElseThrow(() -> new EntityNotFoundException(
            LoginMessage.ACCOUNTWITHEMPLOYEEID_NOT_FOUND.format(employeeId)
        ));

    authorizationValidatorService.validateRolePermission(authentication, "modify account employee");
    authorizationValidatorService.validateAccountNotInUse(account, "modify", "account");

    account.setRoleId(request.getRoleId());

    return authRepository.save(account);
  }

  @Override
  @Transactional
  public void deleteAccount(String employeeId, Authentication authentication) {
    EmployeeAccount account = authRepository
        .findById(employeeId)
        .orElseThrow(() -> new EntityNotFoundException(
            LoginMessage.ACCOUNTWITHEMPLOYEEID_NOT_FOUND.format(employeeId)
        ));

    authorizationValidatorService.validateRolePermission(authentication, "delete account employee");
    authorizationValidatorService.validateAccountNotInUse(account, "delete", "account");

    authRepository.delete(account);
  }

  @Override
  public void adminLogout(String username) {
    redisSessionService.deleteSession(username);
  }
}

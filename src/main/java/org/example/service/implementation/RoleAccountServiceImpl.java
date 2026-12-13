package org.example.service.implementation;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.request.RoleRequest;
import org.example.dto.response.RoleResponse;
import org.example.enums.RoleMessage;
import org.example.entity.RoleAccount;
import org.example.repository.RoleAccountRepository;
import org.example.service.AuthorizationValidatorService;
import org.example.service.RoleAccountService;
import org.jetbrains.annotations.NotNull;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Service implementation for managing {@link RoleAccount} business operations.
 * Handles creation, retrieval, and deletion of system roles used for user authorization.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleAccountServiceImpl implements RoleAccountService {
  private final RoleAccountRepository repository;
  private final AuthorizationValidatorService validatorService;

  /**
   * Registers a new role account into the system after verifying that
   * the role description does not already exist.
   *
   * @param request the {@link RoleAccount} entity containing the new role details
   * @return the successfully persisted {@link RoleAccount} entity
   */
  @Override
  @Transactional
  public RoleAccount addRole(String request, Authentication authentication) {
    validatorService.validateHumanResource(authentication, "add role");

    repository
        .findByDescription(request)
        .ifPresent(existingRole -> {
          throw new IllegalStateException(
              RoleMessage.DESCRIPTIONALREADYEXIST.getDesc()
          );
        });

    RoleAccount role = new RoleAccount();
    role.setRoleId(generateId());
    role.setDescription(request);

    return repository.save(role);
  }

  @Override
  public List<RoleAccount> getAllRole() {
    return repository.findAll();
  }

  @Override
  public Optional<RoleAccount> getRoleDataById(String employeeId) {
    return repository.findById(employeeId);
  }

  @Override
  public RoleResponse updateRole(String roleId, @NotNull RoleRequest request,
                                 Authentication authentication) {
    validatorService.validateRolePermission(authentication, "modify");

    RoleAccount role = repository.findById(roleId)
        .orElseThrow(() -> new EntityNotFoundException(RoleMessage.ID_NOT_FOUND.format(roleId)));

    role.setDescription(request.getDescription());

    return RoleResponse
        .builder()
        .description(role.getDescription())
        .build();
  }

  @Override
  @Transactional
  public void deleteRole(String roleId, Authentication authentication) {
    validatorService.validateHumanResource(authentication, "delete");

    RoleAccount roleAccount = repository.findById(roleId)
        .orElseThrow(() -> new EntityNotFoundException(RoleMessage.NOT_FOUND.format(roleId)));

    repository.delete(roleAccount);
  }

  private @NotNull String generateId() {
    String prefix = "R";

    int lastNumber = repository
        .findAll()
        .stream()
        .map(RoleAccount::getRoleId)
        .filter(id -> id != null && id.matches("^R\\d+$"))
        .mapToInt(id -> Integer.parseInt(id.substring(prefix.length())))
        .max()
        .orElse(0);

    return prefix + String.format("%02d", lastNumber + 1);
  }
}


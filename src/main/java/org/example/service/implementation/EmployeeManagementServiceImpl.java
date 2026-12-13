package org.example.service.implementation;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.request.AddEmployeeRequest;
import org.example.dto.response.AddEmployeeResponse;
import org.example.dto.response.GetEmployeeByIdResponse;
import org.example.dto.response.ShowEmployeeResponse;
import org.example.entity.Employee;
import org.example.entity.EmployeeAccount;
import org.example.enums.EmployeeMessage;
import org.example.repository.EmployeeAccountRepository;
import org.example.repository.EmployeeRepository;
import org.example.service.AuthorizationValidatorService;
import org.example.service.EmployeeManagementService;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Service implementation for managing employee data.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeManagementServiceImpl implements EmployeeManagementService {
  private final EmployeeRepository repository;
  private final EmployeeAccountRepository employeeAccountRepository;
  private final AuthorizationValidatorService authorizationValidatorService;

  @Override
  @Transactional
  public AddEmployeeResponse addEmployees(
      AddEmployeeRequest request,
      Authentication authentication
  ) {
    authorizationValidatorService.validateHumanResource(authentication, "register employee");
    String nik = request.getNik();

    if (repository.existsByNik(request.getNik())) {
      throw new IllegalStateException(
          String.format(
              EmployeeMessage.ALREADY_EXIST.getDesc(),
              nik
          )
      );
    }

    Employee employee = new Employee();
    employee.setEmployeeId(generateId());
    employee.setNik(nik);
    employee.setFullName(request.getFullName());
    employee.setGender(request.getGender());
    employee.setPlaceOfBirth(request.getPlaceOfBirth());
    employee.setDateOfBirth(request.getDateOfBirth());
    employee.setAddress(request.getAddress());
    employee.setPhoneNumber(request.getPhoneNumber());
    employee.setPosition(request.getPosition());
    employee.setBankNames(request.getBankNames());
    employee.setAccountNumber(request.getAccountNumber());
    employee.setNpwp(request.getNpwp());

    repository.save(employee);

    return AddEmployeeResponse
        .builder()
        .employeeId(employee.getEmployeeId())
        .nik(employee.getNik())
        .fullName(employee.getFullName())
        .gender(employee.getGender())
        .placeOfBirth(employee.getPlaceOfBirth())
        .dateOfBirth(employee.getDateOfBirth())
        .address(employee.getAddress())
        .phoneNumber(employee.getPhoneNumber())
        .position(employee.getPosition())
        .bankNames(employee.getBankNames())
        .accountNumber(employee.getAccountNumber())
        .npwp(employee.getNpwp())
        .build();
  }

  @Override
  public List<ShowEmployeeResponse> getAllEmployees() {
    return repository
        .findAll()
        .stream()
        .map(employees -> ShowEmployeeResponse
            .builder()
            .employeeId(employees.getEmployeeId())
            .fullName(employees.getFullName())
            .gender(employees.getGender())
            .position(employees.getPosition())
            .build())
        .toList();
  }

  @Override
  public GetEmployeeByIdResponse getEmployeeById(String employeeId) {
    Employee employee = repository
        .findById(employeeId)
        .orElseThrow(() -> {
          log.warn("Employee search failed: ID {} not found", employeeId);
          return new IllegalArgumentException(
              messageNotFound(employeeId));
        });

    return GetEmployeeByIdResponse
        .builder()
        .employeeId(employee.getEmployeeId())
        .nik(employee.getNik())
        .fullName(employee.getFullName())
        .gender(employee.getGender())
        .placeOfBirth(employee.getPlaceOfBirth())
        .dateOfBirth(employee.getDateOfBirth())
        .address(employee.getAddress())
        .phoneNumber(employee.getPhoneNumber())
        .position(employee.getPosition())
        .bankNames(employee.getBankNames())
        .accountNumber(employee.getAccountNumber())
        .npwp(employee.getNpwp())
        .build();
  }

  @Override
  public ShowEmployeeResponse getEmployeeByUsername(String username) {

    EmployeeAccount account = employeeAccountRepository
        .findByUsername(username)
        .orElseThrow(() -> {
          log.warn("Employee account not found for username: {}", username);
          return new IllegalArgumentException(
              "Employee with the specified username not found"
          );
        });

    String employeeId = account.getEmployeeId();

    Employee employee = repository
        .findById(employeeId)
        .orElseThrow(() -> {
          log.warn("Physical employee data not found for ID: {}", employeeId);
          return new IllegalArgumentException(messageNotFound(employeeId));
        });

    return ShowEmployeeResponse
        .builder()
        .employeeId(employee.getEmployeeId())
        .fullName(employee.getFullName())
        .gender(employee.getGender())
        .position(employee.getPosition())
        .build();
  }

  @Override
  @Transactional
  public void deleteEmployees(String employeeId, Authentication authentication) {
    final Employee employee = repository
        .findById(employeeId)
        .orElseThrow(() -> new EntityNotFoundException(
            messageNotFound(employeeId)
        ));

    EmployeeAccount account = employeeAccountRepository
        .findById(employeeId)
        .orElseThrow(() -> new IllegalArgumentException(
            "Employee with the specified employee id not found"
        ));

    authorizationValidatorService.validateHumanResource(authentication, "delete employee");
    authorizationValidatorService.validateAccountNotInUse(account, "delete", "employee");

    employeeAccountRepository.delete(account);
    repository.delete(employee);
  }

  @Override
  @Transactional
  public AddEmployeeResponse update(
      String employeeId,
      @NonNull AddEmployeeRequest request,
      Authentication authentication
  ) {
    authorizationValidatorService.validateHumanResource(authentication, "modify");

    Employee employee = repository
        .findById(employeeId)
        .orElseThrow(() -> new EntityNotFoundException(
            messageNotFound(employeeId)
        ));

    employee.setNik(request.getNik());
    employee.setFullName(request.getFullName());
    employee.setGender(request.getGender());
    employee.setPlaceOfBirth(request.getPlaceOfBirth());
    employee.setDateOfBirth(request.getDateOfBirth());
    employee.setAddress(request.getAddress());
    employee.setPhoneNumber(request.getPhoneNumber());
    employee.setPosition(request.getPosition());
    employee.setBankNames(request.getBankNames());
    employee.setAccountNumber(request.getAccountNumber());
    employee.setNpwp(request.getNpwp());

    Employee updatedEmployee = repository.save(employee);

    return AddEmployeeResponse
        .builder()
        .nik(updatedEmployee.getNik())
        .fullName(updatedEmployee.getFullName())
        .gender(updatedEmployee.getGender())
        .placeOfBirth(updatedEmployee.getPlaceOfBirth())
        .dateOfBirth(updatedEmployee.getDateOfBirth())
        .address(updatedEmployee.getAddress())
        .phoneNumber(updatedEmployee.getPhoneNumber())
        .position(updatedEmployee.getPosition())
        .bankNames(updatedEmployee.getBankNames())
        .accountNumber(updatedEmployee.getAccountNumber())
        .npwp(updatedEmployee.getNpwp())
        .build();
  }

  private @NotNull String generateId() {
    String prefix = "BRM";

    int lastNumber = repository
        .findAll()
        .stream()
        .map(Employee::getEmployeeId)
        .filter(id -> id != null && id.matches("^BRM\\d+$"))
        .mapToInt(id -> Integer.parseInt(id.substring(prefix.length())))
        .max()
        .orElse(0);
    return prefix + (lastNumber + 1);
  }

  private String messageNotFound(String employeeId) {
    return EmployeeMessage.NOT_FOUND.format(employeeId);
  }
}

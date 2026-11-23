package org.example.controller;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.common.ApiResponse;
import org.example.dto.employee.AddEmployeeRequest;
import org.example.dto.employee.AddEmployeeResponse;
import org.example.dto.employee.GetEmployeeByIdResponse;
import org.example.dto.employee.ShowEmployeeResponse;
import org.example.model.employee.Employee;
import org.example.service.employee.EmployeeManagementService;
import org.jetbrains.annotations.NotNull;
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
 * Employee Management Controller.
 */
@Slf4j
@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {
  private final EmployeeManagementService employeeManagementService;

  /**
   * Adds a new employee record to the system.
   *
   * <p>This method receives validated employee registration details from the request body,
   * processes the creation through the org.example.service layer,
   * and logs the execution lifecycle.</p>
   *
   * @param request the {@link AddEmployeeRequest} object containing the new employee data.
   * @return a {@link ResponseEntity} containing the {@link AddEmployeeResponse} and
   *      HTTP status 201 (Created) upon successful persistence.
   */
  @PostMapping
  public ResponseEntity<ApiResponse<AddEmployeeResponse>> addEmployee(
      @Valid @RequestBody AddEmployeeRequest request) {

    AddEmployeeResponse response =
        employeeManagementService.addEmployees(request);

    ApiResponse<AddEmployeeResponse> apiResponse = ApiResponse.<AddEmployeeResponse>builder()
        .success(true)
        .message("Add employee successfully")
        .data(response)
        .build();

    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(apiResponse);
  }

  /**
   * Retrieves a list of all employee records registered in the system.
   *
   * @return a {@link ResponseEntity} containing a list of {@link ShowEmployeeResponse} objects
   *      with HTTP status 200 (OK).
   */
  @GetMapping
  public ResponseEntity<ApiResponse<List<ShowEmployeeResponse>>> getAllEmployees() {

    List<ShowEmployeeResponse> employees =
        employeeManagementService.getAllEmployees();

    ApiResponse<List<ShowEmployeeResponse>> apiResponse =
        ApiResponse.<List<ShowEmployeeResponse>>builder()
            .success(true)
            .message("Employees retrieved successfully")
            .data(employees)
            .build();

    return ResponseEntity.ok(apiResponse);
  }

  /**
   * Retrieves specific employee details based on the provided employee ID.
   *
   * <p>This method queries a single employee record using the specified path variable.</p>
   *
   * @param employeeId the unique identifier of the target employee.
   * @return a {@link ResponseEntity} containing the found {@link Employee} object with
   *      HTTP status 200 (OK), or HTTP status 400 (Bad Request) if validation or lookup fails.
   */
  @GetMapping("/{employeeId}")
  public ResponseEntity<ApiResponse<GetEmployeeByIdResponse>> getEmployeeById(
      @PathVariable String employeeId
  ) {
    GetEmployeeByIdResponse response =
        employeeManagementService.getEmployeeById(employeeId);

    return ResponseEntity.ok(
        ApiResponse
            .<GetEmployeeByIdResponse>builder()
            .success(true)
            .message("Employee successfully retrieved")
            .data(response)
            .build()
    );
  }

  /**
   * Retrieves the profile information of the currently authenticated employee.
   *
   * <p>This method extracts the active username from the Spring Security context
   * to fetch the corresponding employee record.</p>
   *
   * @param authentication the current security authentication object containing session details.
   * @return a {@link ResponseEntity} containing the {@link Employee} profile data
   *      with HTTP status 200 (OK).
   */
  @GetMapping("/me")
  public ResponseEntity<ApiResponse<ShowEmployeeResponse>> getMyProfile(
      @NotNull Authentication authentication) {

    String currentUsername = authentication.getName();

    ShowEmployeeResponse profile =
        employeeManagementService.getEmployeeByUsername(
            currentUsername
        );

    ApiResponse<ShowEmployeeResponse> response =
        ApiResponse.<ShowEmployeeResponse>builder()
            .success(true)
            .message("Profile retrieved successfully")
            .data(profile)
            .build();

    return ResponseEntity.ok(response);
  }

  /**
   * Deletes an employee record by their unique identifier.
   *
   * @param employeeId the unique identifier of the employee to be deleted
   * @return a ResponseEntity containing the success status and response message
   */
  @DeleteMapping("/{employeeId}")
  public ResponseEntity<ApiResponse<Void>> deleteEmployeeById(
      @PathVariable String employeeId,
      Authentication authentication
  ) {
    employeeManagementService.deleteEmployees(employeeId, authentication);

    return ResponseEntity.ok(
        ApiResponse
            .<Void>builder()
            .success(true)
            .message("Employee successfully deleted")
            .data(null)
            .build()
    );
  }

  /**
   * Updates an existing employee record identified by their unique identifier.
   *
   * @param employeeId the unique identifier of the employee to be updated
   * @param request    the payload containing the updated employee details
   * @return a ResponseEntity containing the API response structure, success status,
   *      update confirmation message, and the updated employee data.
   */
  @PutMapping("/{employeeId}")
  public ResponseEntity<ApiResponse<AddEmployeeResponse>> updateEmployeeById(
      @PathVariable String employeeId,
      @Valid @RequestBody AddEmployeeRequest request,
      Authentication authentication
  ) {

    AddEmployeeResponse response = employeeManagementService.update(
        employeeId,
        request,
        authentication
    );
    return ResponseEntity.ok(
        ApiResponse
            .<AddEmployeeResponse>builder()
            .success(true)
            .message("Employee successfully updated")
            .data(response)
            .build()
    );
  }
}

package org.example.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.example.dto.common.ApiResponse;
import org.example.dto.request.CountryCodePhoneRequest;
import org.example.dto.response.CountryCodePhoneResponse;
import org.example.enums.CodePhoneMessage;
import org.example.service.CountryCodePhoneService;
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
 * REST controller for managing country phone code data.
 */
@RestController
@RequestMapping("/api/code-phone")
@RequiredArgsConstructor
public class CountryCodePhoneController {
  private final CountryCodePhoneService service;

  /**
   * Adds a new country calling code entry into the system.
   *
   * @param authentication the current authentication context of the requester
   * @param request        the payload containing country calling code details to create
   * @return a {@link ResponseEntity} with HTTP 201 containing an
   *      {@link ApiResponse} and the created data
   */
  @PostMapping("/add")
  public ResponseEntity<ApiResponse<CountryCodePhoneResponse>> addCodePhones(
      Authentication authentication,
      @RequestBody CountryCodePhoneRequest request
  ) {
    CountryCodePhoneResponse response = service
        .addCountryCodePhone(request, authentication);

    ApiResponse<CountryCodePhoneResponse> apiResponse = ApiResponse
        .<CountryCodePhoneResponse>builder()
        .success(true)
        .message(CodePhoneMessage.ADD_SUCCESS.getDesc())
        .data(response)
        .build();

    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(apiResponse);
  }

  /**
   * Retrieves a list of all available country phone codes.
   *
   * @return a {@link ResponseEntity} containing a list of {@link CountryCodePhoneResponse}
   *         objects with HTTP status 200 (OK)
   */
  @GetMapping
  public ResponseEntity<ApiResponse<List<CountryCodePhoneResponse>>> findCountryCodes() {
    List<CountryCodePhoneResponse> response = service.findCountryCodes();

    ApiResponse<List<CountryCodePhoneResponse>> apiResponse = ApiResponse
        .<List<CountryCodePhoneResponse>>builder()
        .success(true)
        .message(CodePhoneMessage.RETRIEVE_SUCCESS.getDesc())
        .data(response)
        .build();

    return ResponseEntity.ok(apiResponse);
  }

  /**
   * Updates an existing country calling code entry based on its ISO code and request payload.
   *
   * @param authentication the current authentication context of the requester
   * @param isoCode        the ISO country code identifying the record to update
   * @param request        the payload containing updated country calling code details
   * @return a {@link ResponseEntity} containing an {@link ApiResponse} with the updated data
   */
  @PutMapping("/{isoCode}")
  public ResponseEntity<ApiResponse<CountryCodePhoneResponse>> updateCodePhone(
      Authentication authentication,
      @PathVariable String isoCode,
      @RequestBody CountryCodePhoneRequest request) {
    CountryCodePhoneResponse response = service.updateCodePhone(isoCode, request, authentication);

    ApiResponse<CountryCodePhoneResponse> apiResponse = ApiResponse
        .<CountryCodePhoneResponse>builder()
        .success(true)
        .message(CodePhoneMessage.UPDATE_SUCCESSFULL.getDesc())
        .data(response)
        .build();

    return ResponseEntity.ok(apiResponse);
  }

  /**
   * Deletes an existing country calling code entry based on its ISO code.
   *
   * @param isoCode        the ISO country code identifying the record to be deleted
   * @param authentication the current authentication context of the requester
   */
  @DeleteMapping("/{isoCode}")
  public ResponseEntity<Void> deleteCodePhone(@PathVariable String isoCode,
                                              Authentication authentication) {
    service.deleteCountryPhone(isoCode, authentication);

    return ResponseEntity.noContent().build();
  }
}
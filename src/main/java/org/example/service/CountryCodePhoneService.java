package org.example.service;

import java.util.List;
import java.util.Optional;
import org.example.dto.request.CountryCodePhoneRequest;
import org.example.dto.response.CountryCodePhoneResponse;
import org.springframework.security.core.Authentication;

/**
 * Service interface for managing country telephone dialing codes and ISO configurations.
 */
public interface CountryCodePhoneService {

  /**
   * Adds a new country phone code mapping into the system.
   *
   * @param request the {@link CountryCodePhoneRequest} containing country code details to add
   * @return a {@link CountryCodePhoneResponse} representing the newly created country code entry
   */
  CountryCodePhoneResponse addCountryCodePhone(
      CountryCodePhoneRequest request, Authentication authentication);

  /**
   * Retrieves a specific country phone code configuration by its ISO code.
   *
   * @param isoCode the unique ISO country code to search for
   * @return an {@link Optional} containing the found {@link CountryCodePhoneResponse},
   *      or empty if not found
   */
  Optional<CountryCodePhoneResponse> findCountryCodeByIso(String isoCode);

  /**
   * Updates an existing country calling code entry based on its ISO code and request payload.
   *
   * @param isoCode        the ISO country code identifying the record to update
   * @param request        the payload containing updated country calling code details
   * @param authentication the current authentication context of the requester
   * @return the updated {@link CountryCodePhoneResponse}
   */
  CountryCodePhoneResponse updateCodePhone(
      String isoCode, CountryCodePhoneRequest request, Authentication authentication);

  /**
   * Deletes a country phone code configuration from the system based on its ISO code.
   *
   * @param isoCode the unique ISO country code of the entry to delete
   * @param authentication the current authentication context of the requester
   */
  void deleteCountryPhone(String isoCode, Authentication authentication);

  /**
   * Retrieves a list of all available country phone code configurations.
   *
   * @return a {@link List} of {@link CountryCodePhoneResponse} containing all entries
   */
  List<CountryCodePhoneResponse> findCountryCodes();
}
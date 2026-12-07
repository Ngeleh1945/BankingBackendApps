package org.example.service.implementation;

import jakarta.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.request.CountryCodePhoneRequest;
import org.example.dto.response.CountryCodePhoneResponse;
import org.example.enums.CodePhoneMessage;
import org.example.entity.CountryCodePhone;
import org.example.repository.CountryCodePhoneRepository;
import org.example.service.AuthorizationValidatorService;
import org.example.service.CountryCodePhoneService;
import org.jetbrains.annotations.NotNull;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Service implementation for managing country calling code operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CountryCodePhoneServiceImpl implements CountryCodePhoneService {
  private final CountryCodePhoneRepository repository;
  private final AuthorizationValidatorService validatorService;

  @Override
  public CountryCodePhoneResponse addCountryCodePhone(
      @NotNull CountryCodePhoneRequest request, Authentication authentication) {
    validatorService.validateRolePermission(authentication, "add");

    if (repository.existsById(request.getIsoCode())) {
      throw new IllegalStateException(
          CodePhoneMessage.ALREADY_EXIST.format(request.getIsoCode())
      );
    }

    CountryCodePhone countryCodePhone = CountryCodePhone.builder()
        .isoCode(request.getIsoCode().toUpperCase())
        .country(request.getCountry())
        .countryTelephoneCodes(request.getCountryTelephoneCodes())
        .build();

    CountryCodePhone saved = repository.save(countryCodePhone);

    return CountryCodePhoneResponse.builder()
        .isoCode(saved.getIsoCode())
        .country(saved.getCountry())
        .countryTelephoneCodes(saved.getCountryTelephoneCodes())
        .build();
  }

  @Override
  public Optional<CountryCodePhoneResponse> findCountryCodeByIso(String isoCode) {
    return repository.findById(isoCode).map(countryCodePhone -> CountryCodePhoneResponse.builder()
        .isoCode(countryCodePhone.getIsoCode())
        .country(countryCodePhone.getCountry())
        .countryTelephoneCodes(countryCodePhone.getCountryTelephoneCodes())
        .build());
  }

  @Override
  public CountryCodePhoneResponse updateCodePhone(String isoCode,
                                                  @NotNull CountryCodePhoneRequest request,
                                                  Authentication authentication) {
    validatorService.validateRolePermission(authentication, "modify");

    CountryCodePhone codePhone = repository.findById(isoCode)
        .orElseThrow(() -> new EntityNotFoundException(
            CodePhoneMessage.ISOCODE_NOT_FOUND.format(isoCode)
        ));

    codePhone.setIsoCode(request.getIsoCode());
    codePhone.setCountry(request.getCountry());
    codePhone.setCountryTelephoneCodes(request.getCountryTelephoneCodes());

    return CountryCodePhoneResponse.builder()
        .isoCode(codePhone.getIsoCode())
        .country(codePhone.getCountry())
        .countryTelephoneCodes(codePhone.getCountryTelephoneCodes())
        .build();
  }

  @Override
  public void deleteCountryPhone(String isoCode, Authentication authentication) {
    validatorService.validateRolePermission(authentication, "delete");
    CountryCodePhone countryCodePhone = repository.findById(isoCode)
        .orElseThrow(() ->
            new EntityNotFoundException(CodePhoneMessage.ISOCODE_NOT_FOUND.format(isoCode)));

    repository.delete(countryCodePhone);
  }

  @Override
  public List<CountryCodePhoneResponse> findCountryCodes() {
    return repository.findCountryCodes();
  }
}


package org.example.integration.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.example.dto.response.CountryCodePhoneResponse;
import org.example.entity.CountryCodePhone;
import org.example.repository.CountryCodePhoneRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
class CountryCodePhoneRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private CountryCodePhoneRepository countryCodePhoneRepository;

  private void setupTestData() {
    CountryCodePhone c1 = new CountryCodePhone();
    c1.setIsoCode("ID");
    c1.setCountry("Indonesia");
    c1.setCountryTelephoneCodes("62");

    CountryCodePhone c2 = new CountryCodePhone();
    c2.setIsoCode("US");
    c2.setCountry("United States");
    c2.setCountryTelephoneCodes("1");

    CountryCodePhone c3 = new CountryCodePhone();
    c3.setIsoCode("SG");
    c3.setCountry("Singapore");
    c3.setCountryTelephoneCodes("65");

    CountryCodePhone c4 = new CountryCodePhone();
    c4.setIsoCode("JP");
    c4.setCountry("Japan");
    c4.setCountryTelephoneCodes("81");

    countryCodePhoneRepository.save(c1);
    countryCodePhoneRepository.save(c2);
    countryCodePhoneRepository.save(c3);
    countryCodePhoneRepository.save(c4);
  }

  @Test
  @DisplayName("findCountryCodes returns DTO projection ordered by country name")
  void findCountryCodes() {
    setupTestData();

    List<CountryCodePhoneResponse> result = countryCodePhoneRepository.findCountryCodes();

    assertThat(result).hasSize(4);
    assertThat(result.get(0).getIsoCode()).isEqualTo("ID");
    assertThat(result.get(0).getCountry()).isEqualTo("Indonesia");
    assertThat(result.get(0).getCountryTelephoneCodes()).isEqualTo("62");

    assertThat(result.get(1).getIsoCode()).isEqualTo("JP");
    assertThat(result.get(1).getCountry()).isEqualTo("Japan");
    assertThat(result.get(1).getCountryTelephoneCodes()).isEqualTo("81");

    assertThat(result.get(2).getIsoCode()).isEqualTo("SG");
    assertThat(result.get(2).getCountry()).isEqualTo("Singapore");
    assertThat(result.get(2).getCountryTelephoneCodes()).isEqualTo("65");

    assertThat(result.get(3).getIsoCode()).isEqualTo("US");
    assertThat(result.get(3).getCountry()).isEqualTo("United States");
    assertThat(result.get(3).getCountryTelephoneCodes()).isEqualTo("1");
  }

  @Test
  @DisplayName("findCountryCodes returns empty list when no data")
  void findCountryCodesEmpty() {
    List<CountryCodePhoneResponse> result = countryCodePhoneRepository.findCountryCodes();

    assertThat(result).isEmpty();
  }

  @Test
  @DisplayName("Save and find by isoCode")
  void saveAndFindByIsoCode() {
    CountryCodePhone phone = new CountryCodePhone();
    phone.setIsoCode("TEST");
    phone.setCountry("Test Country");
    phone.setCountryTelephoneCodes("999");

    CountryCodePhone saved = countryCodePhoneRepository.save(phone);

    assertThat(saved).isNotNull();
    assertThat(saved.getIsoCode()).isEqualTo("TEST");

    CountryCodePhone found = countryCodePhoneRepository.findById("TEST").orElse(null);
    assertThat(found).isNotNull();
    assertThat(found.getCountry()).isEqualTo("Test Country");
    assertThat(found.getCountryTelephoneCodes()).isEqualTo("999");
  }

  @Test
  @DisplayName("Find all country code phones")
  void findAll() {
    setupTestData();

    List<CountryCodePhone> all = countryCodePhoneRepository.findAll();
    assertThat(all).hasSize(4);
  }

  @Test
  @DisplayName("Update country code phone")
  void updateCountryCodePhone() {
    CountryCodePhone phone = new CountryCodePhone();
    phone.setIsoCode("TEST");
    phone.setCountry("Test Country");
    phone.setCountryTelephoneCodes("999");
    countryCodePhoneRepository.save(phone);

    CountryCodePhone found = countryCodePhoneRepository.findById("TEST").orElseThrow();
    found.setCountry("Updated Country");
    found.setCountryTelephoneCodes("888");
    countryCodePhoneRepository.save(found);

    CountryCodePhone updated = countryCodePhoneRepository.findById("TEST").orElseThrow();
    assertThat(updated.getCountry()).isEqualTo("Updated Country");
    assertThat(updated.getCountryTelephoneCodes()).isEqualTo("888");
  }

  @Test
  @DisplayName("Delete country code phone")
  void deleteCountryCodePhone() {
    CountryCodePhone phone = new CountryCodePhone();
    phone.setIsoCode("TEST");
    phone.setCountry("Test Country");
    phone.setCountryTelephoneCodes("999");
    countryCodePhoneRepository.save(phone);

    countryCodePhoneRepository.deleteById("TEST");

    assertThat(countryCodePhoneRepository.findById("TEST")).isEmpty();
  }

  @Test
  @DisplayName("Find by non-existent isoCode returns empty")
  void findByNonExistentIsoCode() {
    assertThat(countryCodePhoneRepository.findById("NONEXISTENT")).isEmpty();
  }
}
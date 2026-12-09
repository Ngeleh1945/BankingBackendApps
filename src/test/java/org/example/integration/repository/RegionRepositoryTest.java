package org.example.integration.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.example.entity.Region;
import org.example.repository.RegionRepository;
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
class RegionRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private RegionRepository regionRepository;

  private void setupHierarchicalData() {
    Region r1 = new Region("ID-1", "Indonesia", "Jawa Barat", "Bandung", "Cicendo", "Cicendo");
    Region r2 = new Region("ID-2", "Indonesia", "Jawa Barat", "Bandung", "Cicendo", "Ciroyom");
    Region r3 = new Region("ID-3", "Indonesia", "Jawa Barat", "Bandung", "Coblong", "Coblong");
    Region r4 = new Region("ID-4", "Indonesia", "Jawa Barat", "Bogor", "Bogor Tengah", "Babakan");
    Region r5 = new Region("ID-5", "Indonesia", "DKI Jakarta", "Jakarta Pusat", "Menteng", "Menteng");
    Region r6 = new Region("SG-1", "Singapore", "Singapore", "Central", "Downtown Core", "Downtown Core");

    regionRepository.save(r1);
    regionRepository.save(r2);
    regionRepository.save(r3);
    regionRepository.save(r4);
    regionRepository.save(r5);
    regionRepository.save(r6);
  }

  @Test
  @DisplayName("findCountries returns distinct countries ordered alphabetically")
  void findCountries() {
    setupHierarchicalData();

    List<String> countries = regionRepository.findCountries();

    assertThat(countries).containsExactly("Indonesia", "Singapore");
  }

  @Test
  @DisplayName("findStatesByCountry returns distinct states for a country ordered alphabetically")
  void findStatesByCountry() {
    setupHierarchicalData();

    List<String> states = regionRepository.findStatesByCountry("Indonesia");

    assertThat(states).containsExactly("DKI Jakarta", "Jawa Barat");
  }

  @Test
  @DisplayName("findStatesByCountry returns empty list for non-existent country")
  void findStatesByCountryNonExistent() {
    setupHierarchicalData();

    List<String> states = regionRepository.findStatesByCountry("NonExistent");

    assertThat(states).isEmpty();
  }

  @Test
  @DisplayName("findCitiesByCountryAndState returns distinct cities ordered alphabetically")
  void findCitiesByCountryAndState() {
    setupHierarchicalData();

    List<String> cities = regionRepository.findCitiesByCountryAndState("Indonesia", "Jawa Barat");

    assertThat(cities).containsExactly("Bandung", "Bogor");
  }

  @Test
  @DisplayName("findCitiesByCountryAndState returns empty list for non-existent combination")
  void findCitiesByCountryAndStateNonExistent() {
    setupHierarchicalData();

    List<String> cities = regionRepository.findCitiesByCountryAndState("Indonesia", "NonExistent");

    assertThat(cities).isEmpty();
  }

  @Test
  @DisplayName("findDistrictsByCountryStateAndCity returns distinct districts ordered alphabetically")
  void findDistrictsByCountryStateAndCity() {
    setupHierarchicalData();

    List<String> districts = regionRepository.findDistrictsByCountryStateAndCity("Indonesia", "Jawa Barat", "Bandung");

    assertThat(districts).containsExactly("Cicendo", "Coblong");
  }

  @Test
  @DisplayName("findDistrictsByCountryStateAndCity returns empty list for non-existent combination")
  void findDistrictsByCountryStateAndCityNonExistent() {
    setupHierarchicalData();

    List<String> districts = regionRepository.findDistrictsByCountryStateAndCity("Indonesia", "Jawa Barat", "NonExistent");

    assertThat(districts).isEmpty();
  }

  @Test
  @DisplayName("findSubdistricts returns distinct subdistricts ordered alphabetically")
  void findSubdistricts() {
    setupHierarchicalData();

    List<String> subdistricts = regionRepository.findSubdistricts("Indonesia", "Jawa Barat", "Bandung", "Cicendo");

    assertThat(subdistricts).containsExactly("Cicendo", "Ciroyom");
  }

  @Test
  @DisplayName("findSubdistricts returns empty list for non-existent combination")
  void findSubdistrictsNonExistent() {
    setupHierarchicalData();

    List<String> subdistricts = regionRepository.findSubdistricts("Indonesia", "Jawa Barat", "Bandung", "NonExistent");

    assertThat(subdistricts).isEmpty();
  }

  @Test
  @DisplayName("findAllCity returns distinct cities across all countries ordered alphabetically")
  void findAllCity() {
    setupHierarchicalData();

    List<String> cities = regionRepository.findAllCity();

    assertThat(cities).containsExactly("Bandung", "Bogor", "Central", "Jakarta Pusat");
  }

  @Test
  @DisplayName("findAllCity returns empty list when no data")
  void findAllCityEmpty() {
    List<String> cities = regionRepository.findAllCity();

    assertThat(cities).isEmpty();
  }

  @Test
  @DisplayName("Save and find region by regionCode")
  void saveAndFindByRegionCode() {
    Region region = new Region("TEST-1", "TestCountry", "TestState", "TestCity", "TestDistrict", "TestSubdistrict");

    Region saved = regionRepository.save(region);

    assertThat(saved).isNotNull();
    assertThat(saved.getRegionCode()).isEqualTo("TEST-1");

    Region found = regionRepository.findById("TEST-1").orElse(null);
    assertThat(found).isNotNull();
    assertThat(found.getCountry()).isEqualTo("TestCountry");
    assertThat(found.getState()).isEqualTo("TestState");
    assertThat(found.getCity()).isEqualTo("TestCity");
    assertThat(found.getDistrict()).isEqualTo("TestDistrict");
    assertThat(found.getSubDistrict()).isEqualTo("TestSubdistrict");
  }

  @Test
  @DisplayName("Find all regions")
  void findAll() {
    setupHierarchicalData();

    List<Region> all = regionRepository.findAll();
    assertThat(all).hasSize(6);
  }

  @Test
  @DisplayName("Update region")
  void updateRegion() {
    Region region = new Region("TEST-1", "TestCountry", "TestState", "TestCity", "TestDistrict", "TestSubdistrict");
    regionRepository.save(region);

    Region found = regionRepository.findById("TEST-1").orElseThrow();
    found.setCountry("UpdatedCountry");
    found.setState("UpdatedState");
    regionRepository.save(found);

    Region updated = regionRepository.findById("TEST-1").orElseThrow();
    assertThat(updated.getCountry()).isEqualTo("UpdatedCountry");
    assertThat(updated.getState()).isEqualTo("UpdatedState");
  }

  @Test
  @DisplayName("Delete region")
  void deleteRegion() {
    Region region = new Region("TEST-1", "TestCountry", "TestState", "TestCity", "TestDistrict", "TestSubdistrict");
    regionRepository.save(region);

    regionRepository.deleteById("TEST-1");

    assertThat(regionRepository.findById("TEST-1")).isEmpty();
  }

  @Test
  @DisplayName("Find by non-existent regionCode returns empty")
  void findByNonExistentRegionCode() {
    assertThat(regionRepository.findById("NONEXISTENT")).isEmpty();
  }
}
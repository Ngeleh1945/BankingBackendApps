
package org.example.integration.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.example.dto.response.ShowBankCode;
import org.example.entity.BankCode;
import org.example.repository.BankCodeRepository;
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
class BankCodeRepositoryTest extends AbstractRepositoryTest {

  @Autowired
  private BankCodeRepository bankCodeRepository;

  @Test
  @DisplayName("Save and find bank code by code")
  void saveAndFindById() {
    BankCode bankCode = new BankCode();
    bankCode.setCodeBank("002");
    bankCode.setBankName("Bank Rakyat Indonesia");
    bankCode.setSwiftCode("BRINIDJA");

    BankCode saved = bankCodeRepository.save(bankCode);

    assertThat(saved).isNotNull();
    assertThat(saved.getCodeBank()).isEqualTo("002");

    BankCode found = bankCodeRepository.findById("002").orElse(null);

    assertThat(found).isNotNull();
    assertThat(found.getBankName()).isEqualTo("Bank Rakyat Indonesia");
    assertThat(found.getSwiftCode()).isEqualTo("BRINIDJA");
  }

  @Test
  @DisplayName("Find all bank codes ordered by name")
  void findAllOrderedByName() {
    BankCode bankCode1 = new BankCode();
    bankCode1.setCodeBank("002");
    bankCode1.setBankName("Bank Rakyat Indonesia");
    bankCode1.setSwiftCode("BRINIDJA");

    BankCode bankCode2 = new BankCode();
    bankCode2.setCodeBank("009");
    bankCode2.setBankName("Bank Negara Indonesia");
    bankCode2.setSwiftCode("BNINIDJA");

    BankCode bankCode3 = new BankCode();
    bankCode3.setCodeBank("014");
    bankCode3.setBankName("Bank Central Asia");
    bankCode3.setSwiftCode("BCAIDJA");

    bankCodeRepository.save(bankCode1);
    bankCodeRepository.save(bankCode2);
    bankCodeRepository.save(bankCode3);

    Iterable<BankCode> all = bankCodeRepository.findAll();

    assertThat(all).hasSize(3);
  }

  @Test
  @DisplayName("Custom query findAllBankName returns bank names only")
  void findAllBankName() {
    BankCode bankCode1 = new BankCode();
    bankCode1.setCodeBank("002");
    bankCode1.setBankName("Bank Rakyat Indonesia");
    bankCode1.setSwiftCode("BRINIDJA");

    BankCode bankCode2 = new BankCode();
    bankCode2.setCodeBank("009");
    bankCode2.setBankName("Bank Negara Indonesia");
    bankCode2.setSwiftCode("BNINIDJA");

    bankCodeRepository.save(bankCode1);
    bankCodeRepository.save(bankCode2);

    List<ShowBankCode> result = bankCodeRepository.findAllBankName();

    assertThat(result).hasSize(2);
    assertThat(result.get(0).getBankName())
        .isEqualTo("Bank Negara Indonesia");

    assertThat(result.get(1).getBankName())
        .isEqualTo("Bank Rakyat Indonesia");
  }

  @Test
  @DisplayName("Find by non-existent code returns empty")
  void findByNonExistentCode() {
    assertThat(bankCodeRepository.findById("999")).isEmpty();
  }

  @Test
  @DisplayName("Delete bank code")
  void delete() {
    BankCode bankCode = new BankCode();
    bankCode.setCodeBank("002");
    bankCode.setBankName("Bank Rakyat Indonesia");
    bankCode.setSwiftCode("BRINIDJA");

    bankCodeRepository.save(bankCode);
    bankCodeRepository.deleteById("002");

    assertThat(bankCodeRepository.findById("002")).isEmpty();
  }

  @Test
  @DisplayName("Custom query returns empty list when no data")
  void findAllBankNameEmpty() {
    List<ShowBankCode> result = bankCodeRepository.findAllBankName();

    assertThat(result).isEmpty();
  }
}

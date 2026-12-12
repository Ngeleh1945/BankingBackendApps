
package org.example.service.implementation;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.example.dto.common.TransactionHistoryCommand;
import org.example.entity.CashDeposit;
import org.example.entity.TransactionHistory;
import org.example.repository.CashDepositRepository;
import org.example.repository.TransactionHistoryRepository;
import org.example.service.TransactionHistoryService;
import org.example.util.implementation.AuthenticationUtilImpl;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Implements transaction history management and cash deposit record creation.
 */
@Service
@RequiredArgsConstructor
public class TransactionHistoryServiceImpl
    implements TransactionHistoryService {

  private final TransactionHistoryRepository transactionHistoryRepository;
  private final CashDepositRepository cashDepositRepository;
  private final AuthenticationUtilImpl authenticationUtil;

  /**
   * {@inheritDoc}
   */
  @Override
  public TransactionHistory createHistory(
      TransactionHistoryCommand command
  ) {
    TransactionHistory history = new TransactionHistory();

    history.setTransactionId(
        command.transactionId() != null
            ? command.transactionId().toUpperCase()
            : generateTransactionId()
    );

    history.setSenderAccountNumber(command.senderAccountNumber());
    history.setSenderBank(command.senderBank().toUpperCase());
    history.setReceiverAccountNumber(command.receiverAccountNumber());
    history.setReceiverBank(command.receiverBank().toUpperCase());
    history.setAmount(command.amount());
    history.setTransactionType(command.type().toUpperCase());
    history.setStatus(command.status().toUpperCase());

    return transactionHistoryRepository.save(history);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void createCashDeposit(
      TransactionHistory transaction,
      String depositorIdentityNumber,
      String depositorName,
      String branchName,
      Authentication authentication,
      String description
  ) {
    CashDeposit cashDeposit = new CashDeposit();

    cashDeposit.setTransactionId(transaction);
    cashDeposit.setDepositorIdentityNumber(depositorIdentityNumber);
    cashDeposit.setDepositorName(depositorName);
    cashDeposit.setDepositSlipNumber(generateDepositSlipNumber());
    cashDeposit.setBranchName(branchName);
    cashDeposit.setTellerId(
        authenticationUtil.getAuthenticatedEmployeeId(authentication)
    );
    cashDeposit.setDescription(description);

    cashDepositRepository.save(cashDeposit);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String generateTransactionId() {
    String uuid = UUID.randomUUID()
        .toString()
        .replace("-", "");

    String date = Instant.now()
        .atZone(ZoneOffset.UTC)
        .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

    return ("TX-" + date + "-" + uuid.substring(0, 8))
        .toUpperCase();
  }

  /**
   * Generates a deposit slip number using the current UTC date
   * and a randomly generated unique code.
   *
   * @return generated deposit slip number
   */
  private String generateDepositSlipNumber() {
    String date = Instant.now()
        .atZone(ZoneOffset.UTC)
        .format(DateTimeFormatter.BASIC_ISO_DATE);

    String uniqueCode = UUID.randomUUID()
        .toString()
        .substring(0, 8)
        .toUpperCase();

    return "CD-" + date + "-" + uniqueCode;
  }
}

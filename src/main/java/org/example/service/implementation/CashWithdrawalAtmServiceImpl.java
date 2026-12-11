package org.example.service.implementation;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.request.CashWithdrawalAtmRequest;
import org.example.dto.response.CashWithdrawalAtmResponse;
import org.example.entity.CashWithdrawalAtm;
import org.example.entity.TransactionHistory;
import org.example.enums.CashWithdrawalAtmMessage;
import org.example.enums.TransactionType;
import org.example.repository.CashWithdrawalAtmRepository;
import org.example.repository.CashWithdrawalTellerRepository;
import org.example.repository.TransactionHistoryRepository;
import org.example.service.CashWithdrawalAtmService;
import org.springframework.stereotype.Service;

/**
 * Implementation of ATM cash withdrawal metadata management.
 * Provides operations to create, retrieve, and update ATM-specific withdrawal details.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CashWithdrawalAtmServiceImpl implements CashWithdrawalAtmService {

  private final CashWithdrawalAtmRepository cashWithdrawalAtmRepository;
  private final CashWithdrawalTellerRepository cashWithdrawalTellerRepository;
  private final TransactionHistoryRepository transactionHistoryRepository;

  private static final String DISPENSE_STATUS_SUCCESS = "SUCCESS";
  private static final String DISPENSE_STATUS_FAILED = "FAILED";
  private static final String DISPENSE_STATUS_PENDING = "PENDING";

  @Override
  @Transactional
  public CashWithdrawalAtmResponse createAtmWithdrawal(CashWithdrawalAtmRequest request) {
    TransactionHistory transaction = getAndValidateTransaction(request.getTransactionId());

    validateNoExistingAtmMetadata(transaction);
    validateNoTellerMetadata(transaction);

    CashWithdrawalAtm atmWithdrawal = buildAtmWithdrawal(transaction, request);
    CashWithdrawalAtm saved = cashWithdrawalAtmRepository.save(atmWithdrawal);

    log.info("ATM cash withdrawal metadata created for transaction: {}",
        transaction.getTransactionId());
    return mapToResponse(saved);
  }

  @Override
  public Optional<CashWithdrawalAtmResponse> getAtmWithdrawalById(String withdrawalId) {
    return cashWithdrawalAtmRepository
        .findById(withdrawalId)
        .map(this::mapToResponse);
  }

  @Override
  public Optional<CashWithdrawalAtmResponse> getAtmWithdrawalByTransactionId(String transactionId) {
    TransactionHistory transaction = transactionHistoryRepository
        .findById(transactionId)
        .orElse(null);

    if (transaction == null) {
      return Optional.empty();
    }

    return cashWithdrawalAtmRepository
        .findByTransactionId(transaction)
        .map(this::mapToResponse);
  }

  @Override
  @Transactional
  public CashWithdrawalAtmResponse updateDispenseStatus(String withdrawalId,
                                                        String dispenseStatus) {
    validateDispenseStatus(dispenseStatus);

    CashWithdrawalAtm atmWithdrawal = cashWithdrawalAtmRepository
        .findById(withdrawalId)
        .orElseThrow(() -> new EntityNotFoundException(
            CashWithdrawalAtmMessage.ATM_WITHDRAWAL_NOT_FOUND.format(withdrawalId)));

    atmWithdrawal.setDispenseStatus(dispenseStatus.toUpperCase());
    CashWithdrawalAtm saved = cashWithdrawalAtmRepository.save(atmWithdrawal);

    log.info("ATM cash withdrawal dispense status updated to {} for withdrawal: {}",
        dispenseStatus, withdrawalId);
    return mapToResponse(saved);
  }

  @Override
  public boolean existsByTransaction(TransactionHistory transaction) {
    return cashWithdrawalAtmRepository.existsByTransactionId(transaction);
  }

  private TransactionHistory getAndValidateTransaction(String transactionId) {
    TransactionHistory transaction = transactionHistoryRepository
        .findById(transactionId)
        .orElseThrow(() -> new EntityNotFoundException(
            CashWithdrawalAtmMessage.ATM_WITHDRAWAL_TRANSACTION_NOT_FOUND.getDesc()));

    if (!TransactionType.CASH_WITHDRAWAL
        .getDesc()
        .equalsIgnoreCase(transaction.getTransactionType())) {
      throw new IllegalArgumentException(
          CashWithdrawalAtmMessage.ATM_WITHDRAWAL_INVALID_TRANSACTION_TYPE.getDesc()
              + ": " + transactionId);
    }

    return transaction;
  }

  private void validateNoExistingAtmMetadata(TransactionHistory transaction) {
    if (cashWithdrawalAtmRepository.existsByTransactionId(transaction)) {
      throw new IllegalArgumentException(
          CashWithdrawalAtmMessage.ATM_WITHDRAWAL_METADATA_ALREADY_EXISTS.getDesc()
              + ": " + transaction.getTransactionId());
    }
  }

  private void validateNoTellerMetadata(TransactionHistory transaction) {
    if (cashWithdrawalTellerRepository.existsByTransactionId(transaction)) {
      throw new IllegalArgumentException(
          CashWithdrawalAtmMessage.ATM_WITHDRAWAL_TELLER_METADATA_CONFLICT.getDesc()
              + ": " + transaction.getTransactionId());
    }
  }

  private void validateDispenseStatus(String dispenseStatus) {
    String status = dispenseStatus.toUpperCase();
    if (!DISPENSE_STATUS_SUCCESS.equals(status)
        && !DISPENSE_STATUS_FAILED.equals(status)
        && !DISPENSE_STATUS_PENDING.equals(status)) {
      throw new IllegalArgumentException(
          CashWithdrawalAtmMessage.ATM_WITHDRAWAL_INVALID_DISPENSE_STATUS.format(status));
    }
  }

  private CashWithdrawalAtm buildAtmWithdrawal(TransactionHistory transaction,
                                               CashWithdrawalAtmRequest request) {
    CashWithdrawalAtm atmWithdrawal = new CashWithdrawalAtm();
    atmWithdrawal.setTransactionId(transaction);
    atmWithdrawal.setAtmId(request.getAtmId());
    atmWithdrawal.setTerminalId(request.getTerminalId());
    atmWithdrawal.setReferenceNumber(request.getReferenceNumber());
    atmWithdrawal.setDispenseStatus(request
        .getDispenseStatus()
        .toUpperCase());
    return atmWithdrawal;
  }

  private CashWithdrawalAtmResponse mapToResponse(CashWithdrawalAtm atmWithdrawal) {
    return CashWithdrawalAtmResponse
        .builder()
        .withdrawalId(atmWithdrawal.getWithdrawalId())
        .transactionId(atmWithdrawal
            .getTransactionId()
            .getTransactionId())
        .atmId(atmWithdrawal.getAtmId())
        .terminalId(atmWithdrawal.getTerminalId())
        .referenceNumber(atmWithdrawal.getReferenceNumber())
        .dispenseStatus(atmWithdrawal.getDispenseStatus())
        .createdAt(atmWithdrawal.getCreatedAt())
        .build();
  }
}
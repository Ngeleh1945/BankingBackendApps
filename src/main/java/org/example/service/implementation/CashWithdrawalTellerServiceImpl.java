package org.example.service.implementation;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.request.CashWithdrawalTellerRequest;
import org.example.dto.response.CashWithdrawalTellerResponse;
import org.example.entity.CashWithdrawalTeller;
import org.example.entity.TransactionHistory;
import org.example.enums.CashWithdrawalTellerMessage;
import org.example.enums.TransactionType;
import org.example.repository.CashWithdrawalAtmRepository;
import org.example.repository.CashWithdrawalTellerRepository;
import org.example.repository.TransactionHistoryRepository;
import org.example.service.CashWithdrawalTellerService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Implementation of Teller cash withdrawal metadata management.
 * Provides operations to create and retrieve teller-specific withdrawal details.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CashWithdrawalTellerServiceImpl implements CashWithdrawalTellerService {

  private final CashWithdrawalTellerRepository cashWithdrawalTellerRepository;
  private final CashWithdrawalAtmRepository cashWithdrawalAtmRepository;
  private final TransactionHistoryRepository transactionHistoryRepository;

  @Override
  @Transactional
  public CashWithdrawalTellerResponse createTellerWithdrawal(
      CashWithdrawalTellerRequest request, Authentication authentication) {

    TransactionHistory transaction = getAndValidateTransaction(request.getTransactionId());

    validateNoExistingTellerMetadata(transaction);
    validateNoAtmMetadata(transaction);

    String tellerId = extractTellerId(authentication);
    validateTellerIdMatches(tellerId, request.getTellerId());

    CashWithdrawalTeller tellerWithdrawal = buildTellerWithdrawal(transaction, request, tellerId);
    CashWithdrawalTeller saved = cashWithdrawalTellerRepository.save(tellerWithdrawal);

    log.info("Teller cash withdrawal metadata created for transaction: {} by teller: {}",
        transaction.getTransactionId(), tellerId);
    return mapToResponse(saved);
  }

  @Override
  public Optional<CashWithdrawalTellerResponse> getTellerWithdrawalById(String withdrawalId) {
    return cashWithdrawalTellerRepository
        .findById(withdrawalId)
        .map(this::mapToResponse);
  }

  @Override
  public Optional<CashWithdrawalTellerResponse> getTellerWithdrawalByTransactionId(
      String transactionId) {
    TransactionHistory transaction = transactionHistoryRepository
        .findById(transactionId)
        .orElse(null);

    if (transaction == null) {
      return Optional.empty();
    }

    return cashWithdrawalTellerRepository
        .findByTransactionId(transaction)
        .map(this::mapToResponse);
  }

  @Override
  public boolean existsByTransaction(TransactionHistory transaction) {
    return cashWithdrawalTellerRepository.existsByTransactionId(transaction);
  }

  private TransactionHistory getAndValidateTransaction(String transactionId) {
    TransactionHistory transaction = transactionHistoryRepository
        .findById(transactionId)
        .orElseThrow(() -> new EntityNotFoundException(
            CashWithdrawalTellerMessage.TELLER_WITHDRAWAL_TRANSACTION_NOT_FOUND.getDesc()));

    if (!TransactionType.CASH_WITHDRAWAL
        .getDesc()
        .equalsIgnoreCase(transaction.getTransactionType())) {
      throw new IllegalArgumentException(
          CashWithdrawalTellerMessage.TELLER_WITHDRAWAL_INVALID_TRANSACTION_TYPE.getDesc()
              + ": " + transactionId);
    }

    return transaction;
  }

  private void validateNoExistingTellerMetadata(TransactionHistory transaction) {
    if (cashWithdrawalTellerRepository.existsByTransactionId(transaction)) {
      throw new IllegalArgumentException(
          CashWithdrawalTellerMessage.TELLER_WITHDRAWAL_METADATA_ALREADY_EXISTS.getDesc()
              + ": " + transaction.getTransactionId());
    }
  }

  private void validateNoAtmMetadata(TransactionHistory transaction) {
    if (cashWithdrawalAtmRepository.existsByTransactionId(transaction)) {
      throw new IllegalArgumentException(
          CashWithdrawalTellerMessage.TELLER_WITHDRAWAL_ATM_METADATA_CONFLICT.getDesc()
              + ": " + transaction.getTransactionId());
    }
  }

  private String extractTellerId(Authentication authentication) {
    if (authentication == null || !authentication.isAuthenticated()) {
      throw new IllegalStateException(
          CashWithdrawalTellerMessage.TELLER_WITHDRAWAL_UNAUTHENTICATED.getDesc());
    }

    return authentication.getName();
  }

  private void validateTellerIdMatches(String authenticatedTellerId, String requestTellerId) {
    if (!authenticatedTellerId.equals(requestTellerId)) {
      throw new IllegalArgumentException(
          CashWithdrawalTellerMessage.TELLER_WITHDRAWAL_TELLER_ID_MISMATCH.format(
              authenticatedTellerId, requestTellerId));
    }
  }

  private CashWithdrawalTeller buildTellerWithdrawal(TransactionHistory transaction,
                                                     CashWithdrawalTellerRequest request,
                                                     String tellerId) {
    CashWithdrawalTeller tellerWithdrawal = new CashWithdrawalTeller();
    tellerWithdrawal.setTransactionId(transaction);
    tellerWithdrawal.setWithdrawerIdentityNumber(request.getWithdrawerIdentityNumber());
    tellerWithdrawal.setWithdrawerName(request.getWithdrawerName());
    tellerWithdrawal.setWithdrawalSlipNumber(request.getWithdrawalSlipNumber());
    tellerWithdrawal.setBranchName(request.getBranchName());
    tellerWithdrawal.setTellerId(tellerId);
    return tellerWithdrawal;
  }

  private CashWithdrawalTellerResponse mapToResponse(CashWithdrawalTeller tellerWithdrawal) {
    return CashWithdrawalTellerResponse
        .builder()
        .withdrawalId(tellerWithdrawal.getWithdrawalId())
        .transactionId(tellerWithdrawal
            .getTransactionId()
            .getTransactionId())
        .withdrawerIdentityNumber(tellerWithdrawal.getWithdrawerIdentityNumber())
        .withdrawerName(tellerWithdrawal.getWithdrawerName())
        .withdrawalSlipNumber(tellerWithdrawal.getWithdrawalSlipNumber())
        .branchName(tellerWithdrawal.getBranchName())
        .tellerId(tellerWithdrawal.getTellerId())
        .createdAt(tellerWithdrawal.getCreatedAt())
        .build();
  }
}
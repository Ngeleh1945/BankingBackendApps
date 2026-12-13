package org.example.service.implementation;

import lombok.RequiredArgsConstructor;
import org.example.dto.response.BankAccountResponse;
import org.example.entity.BankAccount;
import org.example.enums.BankingChannel;
import org.example.repository.BankAccountRepository;
import org.example.service.AuthorizationValidatorService;
import org.example.service.BalanceInquiryService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Service implementation for handling bank account inquiries across
 * different banking channels.
 */
@Service
@RequiredArgsConstructor
public class BalanceInquiryServiceImpl implements BalanceInquiryService {
  private final BankAccountRepository bankAccountRepository;
  private final AuthorizationValidatorService authorizationValidatorService;

  @Override
  public BankAccountResponse getBankAccount(
      String accountNumber,
      BankingChannel channel,
      Authentication authentication
  ) {
    authorizationValidatorService.validateRolePermission(authentication, "check balance");

    BankAccount bankAccount = bankAccountRepository
        .findById(accountNumber)
        .orElseThrow(() ->
            new IllegalArgumentException("Account number " + accountNumber + " not found"));

    return BankAccountResponse
        .builder()
        .accountNumber(bankAccount.getAccountNumber())
        .balance(bankAccount.getBalance())
        .accountType(bankAccount.getAccountType())
        .nik(bankAccount.getNik())
        .build();
  }
}

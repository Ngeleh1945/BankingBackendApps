package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.dto.common.ApiResponse;
import org.example.dto.response.BankAccountResponse;
import org.example.enums.BankingChannel;
import org.example.service.BalanceInquiryService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller class for balance inquiry configurations and retrieving bank details.
 */
@RestController
@RequestMapping("/api/balance-inquiry")
@RequiredArgsConstructor
public class BalanceInquiryController {
  private final BalanceInquiryService balanceInquiryService;

  /**
   * Retrieves bank account balance details for the specified account number.
   *
   * @param accountNumber  target bank account number
   * @param bankingChannel channel initiating the balance inquiry
   * @param authentication current security authentication context
   * @return HTTP 200 response containing the bank account details wrapped in {@link ApiResponse}
   */
  @GetMapping("/{accountNumber}")
  public ResponseEntity<ApiResponse<BankAccountResponse>> getBalance(
      @PathVariable String accountNumber,
      BankingChannel bankingChannel,
      Authentication authentication
  ) {
    BankAccountResponse response = balanceInquiryService.getBankAccount(
        accountNumber,
        bankingChannel,
        authentication
    );

    return ResponseEntity.ok(
        ApiResponse.success(response, "Bank account retrieved successfully")
    );
  }
}

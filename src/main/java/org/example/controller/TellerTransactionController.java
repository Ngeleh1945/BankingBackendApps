package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.dto.common.ApiResponse;
import org.example.dto.request.CashDepositRequest;
import org.example.dto.response.TransactionResponse;
import org.example.service.TransactionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller handling teller transaction endpoints under {@code /api/teller/transaction}.
 */
@RestController
@RequestMapping("/api/teller/transaction")
@RequiredArgsConstructor
public class TellerTransactionController {
  private final TransactionService transactionService;

  /**
   * Processes a cash deposit transaction into the target account.
   *
   * @param authentication the current authentication context of the authenticated user
   *                       performing the deposit
   * @param request        the cash deposit request payload containing the receiver account
   *                       number and deposit amount
   * @return a {@link ResponseEntity} containing an {@link ApiResponse} with the created
   *                      {@link TransactionResponse} and HTTP status 201 (Created)
   */
  @PostMapping("/cash/deposit")
  public ResponseEntity<ApiResponse<TransactionResponse>> cashDeposit(
      Authentication authentication,
      @RequestBody CashDepositRequest request) {
    TransactionResponse response = transactionService.cashDeposit(
        request.getDepositorIdentityNumber(),
        request.getDepositorName(),
        request.getBranchName(),
        request.getDescription(),
        request.getReceiverAccountNumber(), request.getAmount(), authentication);

    ApiResponse<TransactionResponse> apiResponse = ApiResponse
        .<TransactionResponse>builder()
        .success(true)
        .message("Transaction Success")
        .data(response)
        .build();

    return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(apiResponse);
  }
}

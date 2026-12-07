package org.example.service.implementation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;
import org.example.entity.BankAccount;
import org.example.enums.TransactionMessage;
import org.example.repository.BankAccountRepository;
import org.example.repository.TransactionHistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

  private static final String SENDER_ACC = "112233";
  private static final String RECEIVER_ACC = "223344";
  private static final String NIK_SENDER = "123";
  private static final String NIK_RECEIVER = "234";

  @Mock
  private BankAccountRepository bankAccountRepository;

  @Mock
  private TransactionHistoryRepository transactionHistoryRepository;

  @InjectMocks
  private TransactionServiceImpl transactionService;

  private BankAccount createAccount(String number, String type, String balance, String nik) {
    BankAccount account = new BankAccount();
    account.setAccountNumber(number);
    account.setAccountType(type);
    account.setBalance(new BigDecimal(balance));
    account.setNik(nik);
    return account;
  }

  @Test
  void testTransferSuccess() {
    BigDecimal amount = new BigDecimal("50000");
    BankAccount sender = createAccount( SENDER_ACC, "2", "150000", NIK_SENDER);
    BankAccount receiver = createAccount(RECEIVER_ACC, "3", "50000", NIK_RECEIVER);

    when(bankAccountRepository.findById(SENDER_ACC)).thenReturn(Optional.of(sender));
    when(bankAccountRepository.findById(RECEIVER_ACC)).thenReturn(Optional.of(receiver));

    transactionService.transfer(SENDER_ACC, RECEIVER_ACC, amount);

    assertEquals(new BigDecimal("100000"), sender.getBalance());
    assertEquals(new BigDecimal("100000"), receiver.getBalance());

    verify(bankAccountRepository, times(2)).save(any());
    verify(transactionHistoryRepository, times(1)).save(any());
  }

  @Test
  void testTransferFailed_InsufficientBalance() {
    BigDecimal amount = new BigDecimal("1500000");
    BankAccount sender = createAccount(SENDER_ACC, "2", "150000", NIK_SENDER);
    BankAccount receiver = createAccount(RECEIVER_ACC, "3", "50000", NIK_RECEIVER);

    when(bankAccountRepository.findById(SENDER_ACC)).thenReturn(Optional.of(sender));
    when(bankAccountRepository.findById(RECEIVER_ACC)).thenReturn(Optional.of(receiver));

    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
        () -> transactionService.transfer(SENDER_ACC, RECEIVER_ACC, amount));

    assertEquals(TransactionMessage.INSUFFICIENT_BALANCE.name(), ex.getMessage());
    assertEquals(new BigDecimal("150000"), sender.getBalance());
    assertEquals(new BigDecimal("50000"), receiver.getBalance());

    verify(bankAccountRepository, never()).save(any());
    verify(transactionHistoryRepository, never()).save(any());
  }

  @Test
  void testTransferFailed_SenderNotFound() {
    when(bankAccountRepository.findById(SENDER_ACC)).thenReturn(Optional.empty());

    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
        () -> transactionService.transfer(SENDER_ACC, RECEIVER_ACC, new BigDecimal("50000")));

    assertEquals(TransactionMessage.TRANSFER_FAILED_NOTFOUND.getDesc(), ex.getMessage());
    verify(bankAccountRepository, never()).save(any());
    verify(transactionHistoryRepository, never()).save(any());
  }

  @Test
  void testTransferFailed_DatabaseErrorOnSave() {
    BigDecimal amount = new BigDecimal("50000");
    BankAccount sender = createAccount(SENDER_ACC, "2", "150000", NIK_SENDER);
    BankAccount receiver = createAccount(RECEIVER_ACC, "3", "50000", NIK_RECEIVER);

    when(bankAccountRepository.findById(SENDER_ACC)).thenReturn(Optional.of(sender));
    when(bankAccountRepository.findById(RECEIVER_ACC)).thenReturn(Optional.of(receiver));
    doThrow(new RuntimeException("Database connection lost"))
        .when(transactionHistoryRepository)
        .save(any());

    RuntimeException ex = assertThrows(RuntimeException.class,
        () -> transactionService.transfer(SENDER_ACC, RECEIVER_ACC, amount));

    assertEquals("Database connection lost", ex.getMessage());
    verify(transactionHistoryRepository, times(1)).save(any());
  }
}
package org.example.util;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Utility for generating transaction identifiers and deposit slip numbers.
 * Provides consistent ID generation across transaction operations.
 */
@Component
public class TransactionIdentifierGenerator {

  private static final DateTimeFormatter TRANSACTION_DATE_FORMATTER =
      DateTimeFormatter.ofPattern("yyyyMMddHHmmss").withZone(ZoneOffset.UTC);

  private static final DateTimeFormatter DEPOSIT_DATE_FORMATTER =
      DateTimeFormatter.BASIC_ISO_DATE.withZone(ZoneOffset.UTC);

  private static final String TRANSACTION_PREFIX = "TX-";
  private static final String DEPOSIT_PREFIX = "CD-";
  private static final int UUID_SHORT_LENGTH = 8;

  /**
   * Generates a transaction ID in the format: TX-YYYYMMDDHHMMSS-UUID
   *
   * @return unique transaction identifier
   */
  public String generateTransactionId() {
    String uuid = UUID.randomUUID()
        .toString()
        .replace("-", "");

    String date = TRANSACTION_DATE_FORMATTER.format(Instant.now());

    return (TRANSACTION_PREFIX + date + "-" + uuid.substring(0, UUID_SHORT_LENGTH))
        .toUpperCase();
  }

  /**
   * Generates a deposit slip number in the format: CD-YYYYMMDD-UUID
   *
   * @return unique deposit slip number
   */
  public String generateDepositSlipNumber() {
    String date = DEPOSIT_DATE_FORMATTER.format(Instant.now());

    String uniqueCode = UUID.randomUUID()
        .toString()
        .substring(0, UUID_SHORT_LENGTH)
        .toUpperCase();

    return DEPOSIT_PREFIX + date + "-" + uniqueCode;
  }
}
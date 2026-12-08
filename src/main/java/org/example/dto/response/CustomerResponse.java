package org.example.dto.response;

import java.time.Instant;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Getter;

/**
 * Data Transfer Object (DTO) for returning customer payloads.
 */
@Getter
@Builder
public class CustomerResponse {
  private String nik;
  private String fullName;
  private String placeOfBirth;
  private LocalDate dateOfBirth;
  private String phoneNumber;
  private String gender;
  private String identityAddress;
  private String currentAddress;
  private String emailAddress;
  private String nationality;
  private String maritalStatus;
  private String motherMaidenName;
  private Instant createdAt;
  private Instant updatedAt;
}

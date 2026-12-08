package org.example.dto.request;

import java.time.LocalDate;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Data Transfer Object (DTO) for request customer payloads.
 */
@Getter
@Setter
@Builder
public class CustomerRequest {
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
}

package org.example.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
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
  @NotBlank(message = "NIK cannot be blank")
  private String nik;

  @NotBlank(message = "Full name cannot be blank")
  private String fullName;

  @NotBlank(message = "Place of birth cannot be blank")
  private String placeOfBirth;

  private LocalDate dateOfBirth;

  @NotBlank(message = "Phone number cannot be blank")
  private String phoneNumber;

  @NotBlank(message = "Gender cannot be blank")
  private String gender;

  @NotBlank(message = "Identity address cannot be blank")
  private String identityAddress;

  @NotBlank(message = "Current address cannot be blank")
  private String currentAddress;

  @NotBlank(message = "Email address cannot be blank")
  @Email(message = "Email address format is invalid")
  private String emailAddress;

  @NotBlank(message = "Nationality cannot be blank")
  private String nationality;

  @NotBlank(message = "Marital status cannot be blank")
  private String maritalStatus;

  @NotBlank(message = "Mother maiden name cannot be blank")
  private String motherMaidenName;
}

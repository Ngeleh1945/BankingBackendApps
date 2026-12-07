package org.example.dto.request;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * Data Transfer Object (DTO) for handling new role request payloads.
 */
@Getter
@Setter
@Builder
public class RoleRequest {
  private String roleId;
  private String description;
}

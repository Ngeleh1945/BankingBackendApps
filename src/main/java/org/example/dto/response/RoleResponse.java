package org.example.dto.response;

import lombok.Builder;
import lombok.Setter;

/**
 * Data Transfer Object (DTO) for returning new role payloads.
 */
@Setter
@Builder
public class RoleResponse {
  private String roleId;
  private String description;
}

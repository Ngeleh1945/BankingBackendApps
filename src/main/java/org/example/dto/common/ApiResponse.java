package org.example.dto.common;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ApiResponse<T> {
  private boolean success;
  private String message;
  private T data;

  /**
   * Creates a successful API response with the given data and message.
   *
   * @param data    the response payload
   * @param message the success message
   * @param <T>     the type of the response data
   * @return an ApiResponse with success=true
   */
  public static <T> ApiResponse<T> success(T data, String message) {
    return ApiResponse.<T>builder()
        .success(true)
        .message(message)
        .data(data)
        .build();
  }

  /**
   * Creates a successful API response for resource creation (HTTP 201).
   *
   * @param data    the created resource
   * @param message the success message
   * @param <T>     the type of the response data
   * @return an ApiResponse with success=true
   */
  public static <T> ApiResponse<T> created(T data, String message) {
    return success(data, message);
  }
}

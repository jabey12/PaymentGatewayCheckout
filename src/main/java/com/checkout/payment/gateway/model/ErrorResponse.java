package com.checkout.payment.gateway.model;

import java.time.Instant;

/**
 * Model to be returned in response to a request that runs into an error.
 *
 */
public class ErrorResponse {
  private final String message;
  private final String timestamp;

  public ErrorResponse(String message) {
    this.message = message;
    this.timestamp = String.valueOf(Instant.now());
  }

  public String getMessage() {
    return message;
  }

  public String getTimestamp() {
    return timestamp;
  }

  @Override
  public String toString() {
    return "ErrorResponse{" +
        "message='" + message + '\'' +
        ", timestamp='" + timestamp + '\'' +
        '}';
  }
}

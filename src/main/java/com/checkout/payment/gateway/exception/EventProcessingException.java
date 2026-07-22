package com.checkout.payment.gateway.exception;

/**
 * Exception thrown when the bank lookup runs into an issue
 *
 */
public class EventProcessingException extends RuntimeException{
  public EventProcessingException(String message) {
    super(message);
  }
}

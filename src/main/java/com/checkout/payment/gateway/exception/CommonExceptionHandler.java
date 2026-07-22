package com.checkout.payment.gateway.exception;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.model.ErrorResponse;
import com.checkout.payment.gateway.model.PostPaymentResponse;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Handler for providing exception handling across the application.
 *
 */
@ControllerAdvice
public class CommonExceptionHandler {

  private static final Logger LOG = LoggerFactory.getLogger(CommonExceptionHandler.class);

  /**
   * Handles {@link EventProcessingException} thrown across the application.
   * <p>The error will be logged and returned in a {@link ResponseEntity} with a HTTP 400 Bad Request
   * status.</p>
   *
   * @param ex Exception thrown
   * @return ResponseEntity<ErrorResponse>
   */
  @ExceptionHandler(EventProcessingException.class)
  public ResponseEntity<ErrorResponse> handleEventProcessingException(EventProcessingException ex) {
    LOG.error("Event process exception happened", ex);

    ErrorResponse errorResponse = new ErrorResponse(ex.getMessage());

    return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(errorResponse);
  }

  /**
   * Handles {@link MethodArgumentNotValidException} thrown across the application.
   * This usually occurs when a request with a body containing invalid fields is submitted.
   * <p>The error will be logged and returned in a {@link ResponseEntity} with a HTTP 400 Bad Request
   * status.</p>
   *
   * @param ex Exception thrown
   * @return ResponseEntity<ErrorResponse>
   */
  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<PostPaymentResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {

    Map<String, String> fieldErrors = new HashMap<>();
    for (FieldError error : ex.getBindingResult().getFieldErrors()) {
      fieldErrors.put(error.getField(), error.getDefaultMessage());
    }

    LOG.error("Validation of payment request failed: {}", fieldErrors);

    PostPaymentResponse postPaymentResponse = new PostPaymentResponse();
    postPaymentResponse.setStatus(PaymentStatus.REJECTED);
    postPaymentResponse.setErrorReason(fieldErrors.toString());

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(postPaymentResponse);
  }

  /**
   * Handles {@link MissingServletRequestParameterException} thrown across the application.
   * This occurs when a request is submitted without required request parameters.
   * <p>The error will be logged and returned in a {@link ResponseEntity} with a HTTP 400 Bad Request
   * status.</p>
   *
   * @param ex Exception thrown
   * @return ResponseEntity<ErrorResponse>
   */
  @ExceptionHandler(MissingServletRequestParameterException.class)
  public ResponseEntity<ErrorResponse> handleMissingRequestParameter(MissingServletRequestParameterException ex) {
    LOG.error("Missing servlet parameter in request", ex);

    ErrorResponse errorResponse = new ErrorResponse(ex.getMessage());

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
  }

  /**
   * Handles {@link MethodArgumentTypeMismatchException} thrown across the application.
   * This occurs when a request is submitted where the request parameters are of a different type to
   * what is expected.
   * <p>The error will be logged and returned in a {@link ResponseEntity} with a HTTP 400 Bad Request
   * status.</p>
   *
   * @param ex Exception thrown
   * @return ResponseEntity<ErrorResponse>
   */
  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<ErrorResponse> handleInvalidArgumentType(MethodArgumentTypeMismatchException ex) {
    LOG.error("Invalid argument supplied in request", ex);

    ErrorResponse errorResponse = new ErrorResponse(ex.getMessage());

    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
  }
}

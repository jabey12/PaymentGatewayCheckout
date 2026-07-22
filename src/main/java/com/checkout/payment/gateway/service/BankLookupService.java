package com.checkout.payment.gateway.service;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.model.BankLookupResponse;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * Service to process payments via an external bank lookup service.
 *
 */
@Service
public class BankLookupService {

  private static final Logger LOG = LoggerFactory.getLogger(BankLookupService.class);
  private final RestTemplate restTemplate;

  private static final String BANK_LOOKUP_URL = "http://localhost:8080/payments";

  public BankLookupService() {
    this.restTemplate = new RestTemplate();
  }

  /**
   * Sends a payment request to the external bank payment lookup API.
   * <p>If successful, it will return a {@link BankLookupResponse} to indicate either an
   * authorised or declined payment.</p>
   * <p>If the lookup fails (e.g. server is down), two further retries will be attempted in case
   * of intermittent issues. If failure continues, then null will be returned.</p>
   *
   * @param request The payment request to be evaluated
   * @return {@link BankLookupResponse}
   */
  @Retryable(
      value = {Exception.class},
      maxAttempts = 3,
      backoff = @Backoff(delay = 1000)
  )
  public BankLookupResponse submitPaymentToBank(PostPaymentRequest request) {
    LOG.debug("Sending payment request to bank...");

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    HttpEntity<PostPaymentRequest> entity = new HttpEntity<>(request, headers);

    //Send payment request to bank lookup
    ResponseEntity<BankLookupResponse> response = restTemplate.postForEntity(
        BANK_LOOKUP_URL,
        entity,
        BankLookupResponse.class
    );

    // If the bank returns a success, return the response body
    if (response.getBody() != null && response.getStatusCode().is2xxSuccessful()) {
      LOG.info("Payment successfully evaluated by the bank. Payment has been {}",
          response.getBody().isAuthorised() ? PaymentStatus.AUTHORIZED :PaymentStatus.DECLINED);
      return response.getBody();
    }

    //If not a success, then return null
    LOG.error("Bank payment lookup failed");
    return null;
  }

  /**
   * Provides the behaviour for when all retries on {@link #submitPaymentToBank(PostPaymentRequest)}
   * fail.
   * Null will be returned to signify that no payment has been successfully evaluated.
   *
   * @param e The exception thrown
   * @param request The payment that failed evaluation
   * @return null
   */
  @Recover
  public BankLookupResponse recoverFromBankLookupFailure(Exception e, PostPaymentRequest request) {
    LOG.error("All bank payment lookup attempts failed", e);
    return null;
  }
}
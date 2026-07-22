package com.checkout.payment.gateway.controller;

import com.checkout.payment.gateway.model.PostPaymentRequest;
import com.checkout.payment.gateway.model.PostPaymentResponse;
import com.checkout.payment.gateway.service.PaymentGatewayService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/payment")
@Validated
public class PaymentGatewayController {

  private static final Logger LOG = LoggerFactory.getLogger(PaymentGatewayController.class);
  private final PaymentGatewayService paymentGatewayService;

  public PaymentGatewayController(PaymentGatewayService paymentGatewayService) {
    this.paymentGatewayService = paymentGatewayService;
  }

  /**
   * Retrieves any previously made payment associated with the provided UUID.
   *
   * @param id UUID for the payment
   * @return ResponseEntity<PostPaymentResponse>
   */
  @GetMapping
  public ResponseEntity<PostPaymentResponse> getPostPaymentEventById(@RequestParam UUID id) {
    PostPaymentResponse paymentById = paymentGatewayService.getPaymentById(id);
    return new ResponseEntity<>(paymentById, HttpStatus.OK);
  }

  /**
   * Validates a given {@link PostPaymentRequest} via a bank lookup and returns a {@link PostPaymentResponse}
   * with the payment status of the payment.
   * @param request The payment details to be processed
   * @return ResponseEntity<PostPaymentResponse>
   */
  @PostMapping
  public ResponseEntity<PostPaymentResponse> processPayment(@Valid @RequestBody PostPaymentRequest request) {
    LOG.debug("Received payment request for amount: {}", request.getAmount());
    PostPaymentResponse response = paymentGatewayService.processPayment(request);
    return new ResponseEntity<>(response, HttpStatus.CREATED);
  }

}

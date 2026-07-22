package com.checkout.payment.gateway.service;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.exception.EventProcessingException;
import com.checkout.payment.gateway.model.BankLookupResponse;
import com.checkout.payment.gateway.model.PostPaymentRequest;
import com.checkout.payment.gateway.model.PostPaymentResponse;
import com.checkout.payment.gateway.repository.PaymentsRepository;
import java.time.YearMonth;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class PaymentGatewayService {

  private static final Logger LOG = LoggerFactory.getLogger(PaymentGatewayService.class);

  private final PaymentsRepository paymentsRepository;
  private final BankLookupService bankLookupService;


  public PaymentGatewayService(PaymentsRepository paymentsRepository,
      BankLookupService bankLookupService) {
    this.paymentsRepository = paymentsRepository;
    this.bankLookupService = bankLookupService;
  }


  public PostPaymentResponse getPaymentById(UUID id) {
    LOG.debug("Requesting access to payment with ID {}", id);
    return paymentsRepository.get(id).orElseThrow(() -> new EventProcessingException("Invalid ID"));
  }


  public PostPaymentResponse processPayment(PostPaymentRequest paymentRequest) {
    LOG.debug("Processing new payment request");

    int expiryYear = Integer.parseInt(paymentRequest.getExpiryDate().split("/")[1]);
    int expiryMonth = Integer.parseInt(paymentRequest.getExpiryDate().split("/")[0]);

    //Below handles invalid date including a month which isn't valid
    YearMonth expiryDate = YearMonth.of(expiryYear, expiryMonth);
    if (expiryDate.isBefore(YearMonth.now())) {
      throw new IllegalArgumentException("Expiry date cannot be in the past");
    }

    // Make call to bank lookup to see if the payment is authorised
    // Return null if an error occurred
    BankLookupResponse bankLookupResponse = bankLookupService.submitPaymentToBank(paymentRequest);

    if (bankLookupResponse == null) {
      throw new EventProcessingException("Payment processing failed at the bank");
    }

    PaymentStatus status =
        bankLookupResponse.isAuthorised() ? PaymentStatus.AUTHORIZED : PaymentStatus.DECLINED;

    // Create payment response object
    // Only save last 4 digits of the card number for security reasons
    PostPaymentResponse response = new PostPaymentResponse();
    response.setId(UUID.randomUUID());
    response.setStatus(status);
    response.setCardNumberLastFour(getCardNumberLastFourDigits(paymentRequest.getCardNumber()));
    response.setExpiryMonth(expiryMonth);
    response.setExpiryYear(expiryYear);
    response.setCurrency(paymentRequest.getCurrency());
    response.setAmount(Integer.parseInt(paymentRequest.getAmount()));

    // Save to payments repository
    LOG.info("Payment ({}) evaluated successfully - storing information", response.getId());
    paymentsRepository.add(response);

    return response;
  }

  /**
   * Takes a card number and retrieves the last four digits.
   *
   * @param cardNumber Card number on the request
   * @return String last four figits of card number as String
   */
  private String getCardNumberLastFourDigits(String cardNumber) {
    int cardNumberLength = cardNumber.length();
    return cardNumber.substring(cardNumberLength - 4);
  }

}

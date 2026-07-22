package com.checkout.payment.gateway.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * Model that represents the payment details that are part of the transaction and sent in the
 * request to process the payment.
 *
 */
public class PostPaymentRequest implements Serializable {

  @JsonProperty("card_number")
  @NotBlank(message = "Card number is required")
  @Pattern(regexp = "^\\d{14,19}$", message = "Card number must be numeric and between 14-19 characters long")
  private String cardNumber;

  @JsonProperty("expiry_date")
  @NotBlank(message = "Expiry date is required")
  @Pattern(
      regexp = "^(0[1-9]|1[0-2])/(\\d{2}|\\d{4})$",
      message = "Expiry date must be in MM/YY or MM/YYYY format"
  )
  private String expiryDate;

  @JsonProperty("currency")
  @NotBlank(message = "Currency is required")
  @Pattern(regexp = "^(GBP|USD|EUR)$", message = "Currency must be one of the supported codes: GBP, USD, EUR")
  private String currency;

  @JsonProperty("amount")
  @NotBlank(message = "Amount is required")
  @Pattern(
      regexp = "^[1-9]\\d*$",
      message = "Amount must be positive with no decimals"
  )
  private String amount;

  @JsonProperty("cvv")
  @NotBlank(message = "CVV is required")
  @Pattern(regexp = "^\\d{3,4}$", message = "CVV must be numeric and between 3-4 characters long")
  private String cvv;

  public String getCardNumber() {
    return cardNumber;
  }

  public void setCardNumber(String cardNumber) {
    this.cardNumber = cardNumber;
  }

  public String getCurrency() {
    return currency;
  }

  public void setCurrency(String currency) {
    this.currency = currency;
  }

  public String getAmount() {
    return amount;
  }

  public void setAmount(String amount) {
    this.amount = amount;
  }

  public String getCvv() {
    return cvv;
  }

  public void setCvv(String cvv) {
    this.cvv = cvv;
  }

  public String getExpiryDate() {
    return expiryDate;
  }

  public void setExpiryDate(String expiryDate) {
    this.expiryDate = expiryDate;
  }

  @Override
  public String toString() {
    return "PostPaymentRequest{" +
        "cardNumber=" + cardNumber +
        ", expiryDate=" + expiryDate +
        ", currency='" + currency + '\'' +
        ", amount=" + amount +
        ", cvv=" + cvv +
        '}';
  }
}

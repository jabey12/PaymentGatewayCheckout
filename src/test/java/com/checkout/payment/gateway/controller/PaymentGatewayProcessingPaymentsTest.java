package com.checkout.payment.gateway.controller;


import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.checkout.payment.gateway.model.PostPaymentRequest;
import com.checkout.payment.gateway.service.BankLookupService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

@SpringBootTest
@AutoConfigureMockMvc
class PaymentGatewayProcessingPaymentsTest {

  @Autowired
  private MockMvc mvc;

  @Autowired
  private ObjectMapper objectMapper;

  @SpyBean
  private BankLookupService bankLookupService;

  @Test
  void whenValidDeclinedPaymentRequestThenPaymentIsProcessedSuccessfully() throws Exception {
    PostPaymentRequest request = new PostPaymentRequest();
    request.setAmount(String.valueOf(100));
    request.setCurrency("USD");
    //Ending in even number triggers declined payment
    request.setCardNumber("4242424242424242");
    request.setExpiryDate("12/2028");
    request.setCvv("123");

    mvc.perform(MockMvcRequestBuilders.post("/api/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().is2xxSuccessful())
        .andExpect(jsonPath("$.id").exists())
        .andExpect(jsonPath("$.status").value("Declined"))
        .andExpect(jsonPath("$.amount").value(100))
        .andExpect(jsonPath("$.currency").value("USD"));
  }

  @Test
  void whenValidAuthorisedPaymentRequestThenPaymentIsProcessedSuccessfully() throws Exception {
    PostPaymentRequest request = new PostPaymentRequest();
    request.setAmount(String.valueOf(100));
    request.setCurrency("USD");
    //Ending in odd number triggers authorised payment
    request.setCardNumber("4242424242424245");
    request.setExpiryDate("12/2028");
    request.setCvv("123");

    mvc.perform(MockMvcRequestBuilders.post("/api/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().is2xxSuccessful())
        .andExpect(jsonPath("$.id").exists())
        .andExpect(jsonPath("$.status").value("Authorized"))
        .andExpect(jsonPath("$.amount").value(100))
        .andExpect(jsonPath("$.currency").value("USD"));
  }

  @Test
  void whenPaymentLookupFailsThenRetriesOccurAndBadRequestIsEventuallyReturned() throws Exception {
    PostPaymentRequest request = new PostPaymentRequest();
    request.setAmount(String.valueOf(100));
    request.setCurrency("USD");
    //Ending in 0 triggers failed lookup
    request.setCardNumber("4242424242424240");
    request.setExpiryDate("12/2028");
    request.setCvv("123");

    mvc.perform(MockMvcRequestBuilders.post("/api/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isServiceUnavailable())
        .andExpect(jsonPath("$.message").value("Payment processing failed at the bank"))
        .andExpect(jsonPath("$.timestamp").exists()
        );

    //Assert that retries have occurred
    Mockito.verify(bankLookupService, Mockito.times(3)).submitPaymentToBank(any());
  }

  @Test
  void whenInvalidCVVThenBadRequestIsReturned() throws Exception {
    PostPaymentRequest request = new PostPaymentRequest();
    request.setAmount(String.valueOf(100));
    request.setCurrency("USD");
    request.setCardNumber("4242424242424242");
    request.setExpiryDate("12/2028");
    //CVV is greater than 4 characters
    request.setCvv("123456");

    mvc.perform(MockMvcRequestBuilders.post("/api/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value("Rejected"))
        .andExpect(jsonPath("$.errorReason").value("{cvv=CVV must be numeric and between 3-4 characters long}"));
  }

  @Test
  void whenCardNumberIsInvalidThenBadRequestIsReturned() throws Exception {
    PostPaymentRequest request = new PostPaymentRequest();
    request.setAmount("100");
    request.setCurrency("USD");
    // Card number < 14 digits
    request.setCardNumber("1234");
    request.setExpiryDate("12/2028");
    request.setCvv("123");

    mvc.perform(MockMvcRequestBuilders.post("/api/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value("Rejected"))
        .andExpect(jsonPath("$.errorReason").value("{cardNumber=Card number must be numeric and between 14-19 characters long}"));
  }

  @Test
  void whenExpiryDateIsInvalidThenBadRequestIsReturned() throws Exception {
    PostPaymentRequest request = new PostPaymentRequest();
    request.setAmount("100");
    request.setCurrency("USD");
    request.setCardNumber("4242424242424242");
    //Invalid date
    request.setExpiryDate("13/2028");
    request.setCvv("123");

    mvc.perform(MockMvcRequestBuilders.post("/api/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value("Rejected"))
        .andExpect(jsonPath("$.errorReason").value("{expiryDate=Expiry date must be in MM/YY or MM/YYYY format}"));
  }

  @Test
  void whenCurrencyIsUnsupportedThenBadRequestIsReturned() throws Exception {
    PostPaymentRequest request = new PostPaymentRequest();
    request.setAmount("100");
    //Not an accepted currency
    request.setCurrency("JPY");
    request.setCardNumber("4242424242424242");
    request.setExpiryDate("12/2028");
    request.setCvv("123");

    mvc.perform(MockMvcRequestBuilders.post("/api/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value("Rejected"))
        .andExpect(jsonPath("$.errorReason").value("{currency=Currency must be one of the supported codes: GBP, USD, EUR}"));
  }

  @Test
  void whenAmountIsInvalidThenBadRequestIsReturned() throws Exception {
    PostPaymentRequest request = new PostPaymentRequest();
    //Negative amount
    request.setAmount("-19");
    request.setCurrency("USD");
    request.setCardNumber("4242424242424242");
    request.setExpiryDate("12/2028");
    request.setCvv("123");

    mvc.perform(MockMvcRequestBuilders.post("/api/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value("Rejected"))
        .andExpect(jsonPath("$.errorReason").value("{amount=Amount must be positive with no decimals}"));
  }


  @Test
  void whenEmptyPaymentRequestThenBadRequestIsReturned() throws Exception {
    //Empty payment request
    PostPaymentRequest request = new PostPaymentRequest();

    mvc.perform(MockMvcRequestBuilders.post("/api/payment")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.status").value("Rejected"))
        .andExpect(jsonPath("$.errorReason", containsString("expiryDate=Expiry date is required")))
        .andExpect(jsonPath("$.errorReason", containsString("cvv=CVV is required")))
        .andExpect(jsonPath("$.errorReason", containsString("amount=Amount is required")))
        .andExpect(jsonPath("$.errorReason", containsString("currency=Currency is required")))
        .andExpect(jsonPath("$.errorReason", containsString("cardNumber=Card number is required")));
  }

}

package com.checkout.payment.gateway.controller;


import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.checkout.payment.gateway.enums.PaymentStatus;
import com.checkout.payment.gateway.model.PostPaymentResponse;
import com.checkout.payment.gateway.repository.PaymentsRepository;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

@SpringBootTest
@AutoConfigureMockMvc
class PaymentGatewayRetrievingPaymentsTest {

  @Autowired
  private MockMvc mvc;

  @Autowired
  PaymentsRepository paymentsRepository;

  @Test
  void whenPaymentWithIdExistThenCorrectPaymentIsReturned() throws Exception {
    PostPaymentResponse payment = new PostPaymentResponse();
    payment.setId(UUID.randomUUID());
    payment.setAmount(10);
    payment.setCurrency("USD");
    payment.setStatus(PaymentStatus.AUTHORIZED);
    payment.setExpiryMonth(12);
    payment.setExpiryYear(2024);
    payment.setCardNumberLastFour("4321");

    paymentsRepository.add(payment);

    mvc.perform(MockMvcRequestBuilders.get("/api/payment").param("id", payment.getId().toString()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value(payment.getStatus().getName()))
        .andExpect(jsonPath("$.cardNumberLastFour").value(payment.getCardNumberLastFour()))
        .andExpect(jsonPath("$.expiryMonth").value(payment.getExpiryMonth()))
        .andExpect(jsonPath("$.expiryYear").value(payment.getExpiryYear()))
        .andExpect(jsonPath("$.currency").value(payment.getCurrency()))
        .andExpect(jsonPath("$.amount").value(payment.getAmount()));
  }

  @Test
  void whenPaymentWithIdDoesNotExistThenBadRequestIsReturned() throws Exception {
    mvc.perform(
            MockMvcRequestBuilders.get("/api/payment").param("id", UUID.randomUUID().toString()))
        .andExpect(status().isServiceUnavailable())
        .andExpect(jsonPath("$.message").value("Invalid ID"))
        .andExpect(jsonPath("$.timestamp").exists());
  }

  @Test
  void whenRequestIsCreatedWithoutAnIdThenBadRequestIsReturned() throws Exception {
    mvc.perform(
            MockMvcRequestBuilders.get("/api/payment"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Required request parameter 'id' for method parameter type UUID is not present"))
        .andExpect(jsonPath("$.timestamp").exists());
  }

  @Test
  void whenRequestIsCreatedWithAnInvalidUUIDIdThenBadRequestIsReturned() throws Exception {
    mvc.perform(
            MockMvcRequestBuilders.get("/api/payment").param("id", "NOT_VALID_ID"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Failed to convert value of type 'java.lang.String' to required type 'java.util.UUID'; Invalid UUID string: NOT_VALID_ID"))
        .andExpect(jsonPath("$.timestamp").exists());
  }

}

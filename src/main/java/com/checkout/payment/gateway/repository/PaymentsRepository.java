package com.checkout.payment.gateway.repository;

import com.checkout.payment.gateway.model.PostPaymentResponse;
import java.util.HashMap;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

/**
 * Repository to store payments that have been processed succesfully.
 * This includes authorised and rejected payments.
 */
@Repository
public class PaymentsRepository {

  private final HashMap<UUID, PostPaymentResponse> payments = new HashMap<>();

  /**
   * Adds a payment to the processed payment repository.
   * @param payment The payment to be added
   */
  public void add(PostPaymentResponse payment) {
    payments.put(payment.getId(), payment);
  }

  /**
   * Retrieves a payment from the processed payment repository.
   * @param id The id of the payment to be retrieved
   */
  public Optional<PostPaymentResponse> get(UUID id) {
    return Optional.ofNullable(payments.get(id));
  }

}

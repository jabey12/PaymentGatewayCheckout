package com.checkout.payment.gateway.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.retry.RetryCallback;
import org.springframework.retry.RetryContext;
import org.springframework.retry.RetryListener;
import org.springframework.stereotype.Component;

/**
 * Listener that acts upon a failed bank look up.
 *
 */
@Component
public class BankLookupRetryListener implements RetryListener {

  private static final Logger LOG = LoggerFactory.getLogger(BankLookupRetryListener.class);

  /**
   * On a failed bank lookup, this method to log a warning to indicate the failure and the
   * retry attempt.
   * @param context   the current {@link RetryContext}.
   * @param callback  the current {@link RetryCallback}.
   * @param throwable the last exception that was thrown by the callback.
   */
  @Override
  public <T, E extends Throwable> void onError(RetryContext context, RetryCallback<T, E> callback, Throwable throwable) {
    int attemptNumber = context.getRetryCount();
    LOG.warn("Bank lookup attempt {}/3 failed due to: {}. Retrying...",
        attemptNumber, throwable.getMessage());
  }
}



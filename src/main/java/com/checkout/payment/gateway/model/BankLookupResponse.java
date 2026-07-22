package com.checkout.payment.gateway.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * A model to represent the response from the external bank lookup API.
 *
 */
public class BankLookupResponse {

    @JsonProperty("authorized")
    private boolean authorised;

    @JsonProperty("authorization_code")
    private String authorisationCode;

    public boolean isAuthorised() {
      return authorised;
    }

    public void setAuthorized(boolean authorised) {
      this.authorised = authorised;
    }

    public String getAuthorisationCode() {
      return authorisationCode;
    }

    public void setAuthorisationCode(String authorisationCode) {
      this.authorisationCode = authorisationCode;
    }
}

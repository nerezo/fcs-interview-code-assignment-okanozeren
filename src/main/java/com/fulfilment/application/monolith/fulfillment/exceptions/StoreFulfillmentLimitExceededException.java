package com.fulfilment.application.monolith.fulfillment.exceptions;

public class StoreFulfillmentLimitExceededException extends FulfillmentException {

  public StoreFulfillmentLimitExceededException(String message) {
    super(message);
  }
}

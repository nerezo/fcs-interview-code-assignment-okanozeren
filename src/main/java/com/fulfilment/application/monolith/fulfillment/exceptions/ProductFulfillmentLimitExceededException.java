package com.fulfilment.application.monolith.fulfillment.exceptions;

public class ProductFulfillmentLimitExceededException extends FulfillmentException {

  public ProductFulfillmentLimitExceededException(String message) {
    super(message);
  }
}

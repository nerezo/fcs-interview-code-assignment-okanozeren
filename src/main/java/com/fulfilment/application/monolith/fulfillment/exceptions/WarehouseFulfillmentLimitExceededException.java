package com.fulfilment.application.monolith.fulfillment.exceptions;

public class WarehouseFulfillmentLimitExceededException extends FulfillmentException {

  public WarehouseFulfillmentLimitExceededException(String message) {
    super(message);
  }
}

package com.fulfilment.application.monolith.fulfillment.exceptions;

public abstract class FulfillmentException extends RuntimeException {

  protected FulfillmentException(String message) {
    super(message);
  }
}

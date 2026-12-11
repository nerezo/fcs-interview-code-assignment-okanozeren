package com.fulfilment.application.monolith.allocation.exceptions;

public class StoreAllocationLimitExceededException extends AllocationException {

  public StoreAllocationLimitExceededException(String message) {
    super(message);
  }
}

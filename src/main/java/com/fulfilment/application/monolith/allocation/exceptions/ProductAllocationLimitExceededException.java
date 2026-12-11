package com.fulfilment.application.monolith.allocation.exceptions;

public class ProductAllocationLimitExceededException extends AllocationException {

  public ProductAllocationLimitExceededException(String message) {
    super(message);
  }
}

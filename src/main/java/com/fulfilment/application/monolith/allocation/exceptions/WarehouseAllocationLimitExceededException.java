package com.fulfilment.application.monolith.allocation.exceptions;

public class WarehouseAllocationLimitExceededException extends AllocationException {

  public WarehouseAllocationLimitExceededException(String message) {
    super(message);
  }
}

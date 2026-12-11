package com.fulfilment.application.monolith.allocation.exceptions;

public abstract class AllocationException extends RuntimeException {

  protected AllocationException(String message) {
    super(message);
  }
}

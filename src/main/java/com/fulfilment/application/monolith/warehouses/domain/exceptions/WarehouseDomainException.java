package com.fulfilment.application.monolith.warehouses.domain.exceptions;

public abstract class WarehouseDomainException extends RuntimeException {

  protected WarehouseDomainException(String message) {
    super(message);
  }
}

package com.fulfilment.application.monolith.warehouses.domain.exceptions;

public class MaxWarehousesPerLocationExceededException extends WarehouseDomainException {

  public MaxWarehousesPerLocationExceededException(String message) {
    super(message);
  }
}

package com.fulfilment.application.monolith.warehouses.domain.exceptions;

public class LocationCapacityExceededException extends WarehouseDomainException {

  public LocationCapacityExceededException(String message) {
    super(message);
  }
}

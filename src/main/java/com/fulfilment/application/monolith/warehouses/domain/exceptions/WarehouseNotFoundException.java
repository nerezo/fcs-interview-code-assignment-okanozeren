package com.fulfilment.application.monolith.warehouses.domain.exceptions;

public class WarehouseNotFoundException extends WarehouseDomainException {

  public WarehouseNotFoundException(String message) {
    super(message);
  }
}

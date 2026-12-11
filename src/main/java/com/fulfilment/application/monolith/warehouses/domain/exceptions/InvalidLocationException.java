package com.fulfilment.application.monolith.warehouses.domain.exceptions;

public class InvalidLocationException extends WarehouseDomainException {

  public InvalidLocationException(String message) {
    super(message);
  }
}

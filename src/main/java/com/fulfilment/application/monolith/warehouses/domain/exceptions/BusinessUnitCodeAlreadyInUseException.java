package com.fulfilment.application.monolith.warehouses.domain.exceptions;

public class BusinessUnitCodeAlreadyInUseException extends WarehouseDomainException {

  public BusinessUnitCodeAlreadyInUseException(String message) {
    super(message);
  }
}

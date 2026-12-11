package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.IncompatibleWarehouseReplacementException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.InvalidWarehouseRequestException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.LocationCapacityExceededException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.MaxWarehousesPerLocationExceededException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class WarehouseValidator {

  public void validateForCreation(
      Warehouse warehouse, Location location, List<Warehouse> activeWarehousesAtLocation) {
    if (activeWarehousesAtLocation.size() >= location.maxNumberOfWarehouses) {
      throw new MaxWarehousesPerLocationExceededException(
          "Location '"
              + location.identification
              + "' already has the maximum number of warehouses ("
              + location.maxNumberOfWarehouses
              + ")");
    }

    int usedCapacity =
        activeWarehousesAtLocation.stream().mapToInt(existing -> existing.capacity).sum();
    if (warehouse.capacity == null || warehouse.stock == null) {
      throw new InvalidWarehouseRequestException("Warehouse capacity and stock are required");
    }
    if (usedCapacity + warehouse.capacity > location.maxCapacity) {
      throw new LocationCapacityExceededException(
          "Location '"
              + location.identification
              + "' cannot accommodate this capacity: "
              + usedCapacity
              + " already used of "
              + location.maxCapacity
              + " max");
    }

    if (warehouse.stock > warehouse.capacity) {
      throw new InvalidWarehouseRequestException(
          "Warehouse stock (" + warehouse.stock + ") cannot exceed its capacity (" + warehouse.capacity + ")");
    }
  }

  public void validateForReplacement(Warehouse newWarehouse, Warehouse oldWarehouse) {
    if (newWarehouse.capacity < oldWarehouse.stock) {
      throw new IncompatibleWarehouseReplacementException(
          "New warehouse capacity ("
              + newWarehouse.capacity
              + ") cannot accommodate the stock of the warehouse being replaced ("
              + oldWarehouse.stock
              + ")");
    }

    if (!newWarehouse.stock.equals(oldWarehouse.stock)) {
      throw new IncompatibleWarehouseReplacementException(
          "New warehouse stock ("
              + newWarehouse.stock
              + ") must match the stock of the warehouse being replaced ("
              + oldWarehouse.stock
              + ")");
    }
  }
}

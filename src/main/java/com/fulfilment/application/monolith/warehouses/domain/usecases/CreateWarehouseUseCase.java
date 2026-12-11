package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.BusinessUnitCodeAlreadyInUseException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.InvalidLocationException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;
  private final WarehouseValidator warehouseValidator;

  public CreateWarehouseUseCase(
      WarehouseStore warehouseStore,
      LocationResolver locationResolver,
      WarehouseValidator warehouseValidator) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
    this.warehouseValidator = warehouseValidator;
  }

  @Override
  @Transactional
  public void create(Warehouse warehouse) {
    if (warehouseStore.findByBusinessUnitCode(warehouse.businessUnitCode).isPresent()) {
      throw new BusinessUnitCodeAlreadyInUseException(
          "Business unit code '" + warehouse.businessUnitCode + "' is already in use");
    }

    Location location =
        locationResolver
            .resolveByIdentifier(warehouse.location)
            .orElseThrow(
                () ->
                    new InvalidLocationException(
                        "Location '" + warehouse.location + "' does not exist"));

    List<Warehouse> activeWarehousesAtLocation =
        warehouseStore.getAll().stream()
            .filter(existing -> location.identification.equals(existing.location))
            .filter(existing -> existing.archivedAt == null)
            .toList();

    warehouseValidator.validateForCreation(warehouse, location, activeWarehousesAtLocation);

    warehouse.createdAt = LocalDateTime.now();
    warehouseStore.create(warehouse);
  }
}

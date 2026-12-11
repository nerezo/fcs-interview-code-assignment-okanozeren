package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.BusinessUnitCodeAlreadyInUseException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.InvalidLocationException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

public class CreateWarehouseUseCaseTest {

  private final WarehouseStore warehouseStore = mock(WarehouseStore.class);
  private final LocationResolver locationResolver = mock(LocationResolver.class);
  private final WarehouseValidator warehouseValidator = new WarehouseValidator();

  private final CreateWarehouseUseCase useCase =
      new CreateWarehouseUseCase(warehouseStore, locationResolver, warehouseValidator);

  private static Warehouse warehouse(String buCode, String location, int capacity, int stock) {
    var warehouse = new Warehouse();
    warehouse.businessUnitCode = buCode;
    warehouse.location = location;
    warehouse.capacity = capacity;
    warehouse.stock = stock;
    return warehouse;
  }

  @Test
  public void testCreate_validWarehouse_createsAndStampsCreatedAt() {
    // given
    Warehouse newWarehouse = warehouse("MWH.100", "ZWOLLE-001", 20, 10);
    when(warehouseStore.findByBusinessUnitCode("MWH.100")).thenReturn(Optional.empty());
    when(locationResolver.resolveByIdentifier("ZWOLLE-001"))
        .thenReturn(Optional.of(new Location("ZWOLLE-001", 2, 100)));
    when(warehouseStore.getAll()).thenReturn(List.of());

    // when
    useCase.create(newWarehouse);

    // then
    assertNotNull(newWarehouse.createdAt);
    verify(warehouseStore).create(newWarehouse);
  }

  @Test
  public void testCreate_businessUnitCodeAlreadyInUse_throwsAndNeverPersists() {
    // given
    Warehouse newWarehouse = warehouse("MWH.001", "ZWOLLE-001", 20, 10);
    when(warehouseStore.findByBusinessUnitCode("MWH.001"))
        .thenReturn(Optional.of(warehouse("MWH.001", "ZWOLLE-001", 20, 10)));

    // when / then
    assertThrows(
        BusinessUnitCodeAlreadyInUseException.class, () -> useCase.create(newWarehouse));
    verify(warehouseStore, never()).create(any());
  }

  @Test
  public void testCreate_unknownLocation_throwsAndNeverPersists() {
    // given
    Warehouse newWarehouse = warehouse("MWH.100", "NOWHERE-001", 20, 10);
    when(warehouseStore.findByBusinessUnitCode("MWH.100")).thenReturn(Optional.empty());
    when(locationResolver.resolveByIdentifier("NOWHERE-001")).thenReturn(Optional.empty());

    // when / then
    assertThrows(InvalidLocationException.class, () -> useCase.create(newWarehouse));
    verify(warehouseStore, never()).create(any());
  }
}

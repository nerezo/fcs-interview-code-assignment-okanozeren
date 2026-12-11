package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.IncompatibleWarehouseReplacementException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ArchiveWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

public class ReplaceWarehouseUseCaseTest {

  private final WarehouseStore warehouseStore = mock(WarehouseStore.class);
  private final WarehouseValidator warehouseValidator = new WarehouseValidator();
  private final ArchiveWarehouseOperation archiveWarehouseOperation =
      mock(ArchiveWarehouseOperation.class);
  private final CreateWarehouseOperation createWarehouseOperation =
      mock(CreateWarehouseOperation.class);

  private final ReplaceWarehouseUseCase useCase =
      new ReplaceWarehouseUseCase(
          warehouseStore, warehouseValidator, archiveWarehouseOperation, createWarehouseOperation);

  private static Warehouse warehouse(String buCode, int capacity, int stock) {
    var warehouse = new Warehouse();
    warehouse.businessUnitCode = buCode;
    warehouse.location = "ZWOLLE-001";
    warehouse.capacity = capacity;
    warehouse.stock = stock;
    return warehouse;
  }

  @Test
  public void testReplace_compatibleReplacement_archivesOldThenCreatesNew() {
    // given
    Warehouse oldWarehouse = warehouse("MWH.001", 40, 10);
    Warehouse newWarehouse = warehouse("MWH.001", 50, 10);
    when(warehouseStore.findByBusinessUnitCode("MWH.001")).thenReturn(Optional.of(oldWarehouse));

    // when
    useCase.replace(newWarehouse);

    // then: archive must happen before create, so Create's own location checks exclude the old one
    InOrder order = inOrder(archiveWarehouseOperation, createWarehouseOperation);
    order.verify(archiveWarehouseOperation).archive(oldWarehouse);
    order.verify(createWarehouseOperation).create(newWarehouse);
  }

  @Test
  public void testReplace_noActiveWarehouseForCode_throwsAndNeverMutates() {
    // given
    Warehouse newWarehouse = warehouse("MWH.999", 50, 10);
    when(warehouseStore.findByBusinessUnitCode("MWH.999")).thenReturn(Optional.empty());

    // when / then
    assertThrows(WarehouseNotFoundException.class, () -> useCase.replace(newWarehouse));
    verify(archiveWarehouseOperation, never()).archive(any());
    verify(createWarehouseOperation, never()).create(any());
  }

  @Test
  public void testReplace_stockMismatch_throwsAndNeverMutates() {
    // given
    Warehouse oldWarehouse = warehouse("MWH.001", 40, 10);
    Warehouse newWarehouse = warehouse("MWH.001", 40, 99);
    when(warehouseStore.findByBusinessUnitCode("MWH.001")).thenReturn(Optional.of(oldWarehouse));

    // when / then
    assertThrows(
        IncompatibleWarehouseReplacementException.class, () -> useCase.replace(newWarehouse));
    verify(archiveWarehouseOperation, never()).archive(any());
    verify(createWarehouseOperation, never()).create(any());
  }
}

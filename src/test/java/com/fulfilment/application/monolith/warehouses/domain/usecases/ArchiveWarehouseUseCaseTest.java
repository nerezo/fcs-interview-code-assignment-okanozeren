package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import org.junit.jupiter.api.Test;

public class ArchiveWarehouseUseCaseTest {

  private final WarehouseStore warehouseStore = mock(WarehouseStore.class);
  private final ArchiveWarehouseUseCase useCase = new ArchiveWarehouseUseCase(warehouseStore);

  @Test
  public void testArchive_activeWarehouse_setsArchivedAtAndPersists() {
    // given
    var warehouse = new Warehouse();
    warehouse.businessUnitCode = "MWH.001";

    // when
    useCase.archive(warehouse);

    // then
    assertNotNull(warehouse.archivedAt);
    verify(warehouseStore).update(warehouse);
  }

  @Test
  public void testArchive_alreadyArchived_throws() {
    // given
    var warehouse = new Warehouse();
    warehouse.businessUnitCode = "MWH.001";
    warehouse.archivedAt = java.time.LocalDateTime.now().minusDays(1);

    // when / then
    assertThrows(WarehouseNotFoundException.class, () -> useCase.archive(warehouse));
  }
}

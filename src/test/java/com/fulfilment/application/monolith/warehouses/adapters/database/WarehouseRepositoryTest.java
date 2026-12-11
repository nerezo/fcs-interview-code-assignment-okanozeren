package com.fulfilment.application.monolith.warehouses.adapters.database;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import io.quarkus.test.TestTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class WarehouseRepositoryTest {

  @Inject WarehouseRepository warehouseRepository;

  private static Warehouse newWarehouse(String buCode, String location, int capacity, int stock) {
    var warehouse = new Warehouse();
    warehouse.businessUnitCode = buCode;
    warehouse.location = location;
    warehouse.capacity = capacity;
    warehouse.stock = stock;
    warehouse.createdAt = LocalDateTime.now();
    return warehouse;
  }

  @Test
  public void testFindByBusinessUnitCode_existingActive_returnsIt() {
    // when
    Optional<Warehouse> found = warehouseRepository.findByBusinessUnitCode("MWH.001");

    // then
    assertTrue(found.isPresent());
    assertEquals("ZWOLLE-001", found.get().location);
  }

  @Test
  public void testFindByBusinessUnitCode_nonExisting_returnsEmpty() {
    // when
    Optional<Warehouse> found = warehouseRepository.findByBusinessUnitCode("MWH.DOES-NOT-EXIST");

    // then
    assertTrue(found.isEmpty());
  }

  @Test
  @TestTransaction
  public void testCreate_persistsAndIsFindableAfterwards() {
    // given
    Warehouse warehouse = newWarehouse("MWH.NEW", "ZWOLLE-001", 20, 5);

    // when
    warehouseRepository.create(warehouse);

    // then
    assertTrue(warehouseRepository.findByBusinessUnitCode("MWH.NEW").isPresent());
  }

  @Test
  @TestTransaction
  public void testUpdate_archiving_isExcludedFromActiveLookupButKeptInGetAll() {
    // given
    Warehouse warehouse = warehouseRepository.findByBusinessUnitCode("MWH.001").orElseThrow();
    warehouse.archivedAt = LocalDateTime.now();

    // when
    warehouseRepository.update(warehouse);

    // then
    assertFalse(warehouseRepository.findByBusinessUnitCode("MWH.001").isPresent());
    assertTrue(
        warehouseRepository.getAll().stream()
            .anyMatch(w -> "MWH.001".equals(w.businessUnitCode)));
  }

  @Test
  @TestTransaction
  public void testRemove_deletesTheRowEntirely() {
    // given
    Warehouse warehouse = warehouseRepository.findByBusinessUnitCode("MWH.012").orElseThrow();

    // when
    warehouseRepository.remove(warehouse);

    // then
    assertFalse(
        warehouseRepository.getAll().stream()
            .anyMatch(w -> "MWH.012".equals(w.businessUnitCode)));
  }
}

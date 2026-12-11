package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.IncompatibleWarehouseReplacementException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.InvalidWarehouseRequestException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.LocationCapacityExceededException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.MaxWarehousesPerLocationExceededException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import java.util.List;
import org.junit.jupiter.api.Test;

public class WarehouseValidatorTest {

  private final WarehouseValidator validator = new WarehouseValidator();

  private static Warehouse warehouse(String location, int capacity, int stock) {
    var warehouse = new Warehouse();
    warehouse.businessUnitCode = "MWH.TEST";
    warehouse.location = location;
    warehouse.capacity = capacity;
    warehouse.stock = stock;
    return warehouse;
  }

  @Test
  public void testValidateForCreation_withinLimits_doesNotThrow() {
    // given
    Location location = new Location("ZWOLLE-001", 2, 100);
    Warehouse newWarehouse = warehouse("ZWOLLE-001", 40, 10);

    // when / then
    assertDoesNotThrow(
        () -> validator.validateForCreation(newWarehouse, location, List.of()));
  }

  @Test
  public void testValidateForCreation_maxWarehousesReached_throws() {
    // given
    Location location = new Location("ZWOLLE-001", 1, 100);
    Warehouse existing = warehouse("ZWOLLE-001", 40, 10);
    Warehouse newWarehouse = warehouse("ZWOLLE-001", 40, 10);

    // when / then
    assertThrows(
        MaxWarehousesPerLocationExceededException.class,
        () -> validator.validateForCreation(newWarehouse, location, List.of(existing)));
  }

  @Test
  public void testValidateForCreation_exceedsLocationCapacity_throws() {
    // given
    Location location = new Location("ZWOLLE-001", 5, 50);
    Warehouse existing = warehouse("ZWOLLE-001", 40, 10);
    Warehouse newWarehouse = warehouse("ZWOLLE-001", 20, 10);

    // when / then
    assertThrows(
        LocationCapacityExceededException.class,
        () -> validator.validateForCreation(newWarehouse, location, List.of(existing)));
  }

  @Test
  public void testValidateForCreation_stockExceedsCapacity_throws() {
    // given
    Location location = new Location("ZWOLLE-001", 5, 100);
    Warehouse newWarehouse = warehouse("ZWOLLE-001", 10, 20);

    // when / then
    assertThrows(
        InvalidWarehouseRequestException.class,
        () -> validator.validateForCreation(newWarehouse, location, List.of()));
  }

  @Test
  public void testValidateForCreation_missingCapacityOrStock_throws() {
    // given
    Location location = new Location("ZWOLLE-001", 5, 100);
    Warehouse newWarehouse = warehouse("ZWOLLE-001", 10, 5);
    newWarehouse.stock = null;

    // when / then
    assertThrows(
        InvalidWarehouseRequestException.class,
        () -> validator.validateForCreation(newWarehouse, location, List.of()));
  }

  @Test
  public void testValidateForCreation_negativeCapacityOrStock_throws() {
    // given
    Location location = new Location("ZWOLLE-001", 5, 100);
    Warehouse newWarehouse = warehouse("ZWOLLE-001", -5, -10);

    // when / then
    assertThrows(
        InvalidWarehouseRequestException.class,
        () -> validator.validateForCreation(newWarehouse, location, List.of()));
  }

  @Test
  public void testValidateForReplacement_missingCapacityOrStock_throwsInsteadOfNpe() {
    // given
    Warehouse oldWarehouse = warehouse("ZWOLLE-001", 40, 10);
    Warehouse newWarehouse = warehouse("ZWOLLE-001", 40, 10);
    newWarehouse.capacity = null;

    // when / then
    assertThrows(
        InvalidWarehouseRequestException.class,
        () -> validator.validateForReplacement(newWarehouse, oldWarehouse));
  }

  @Test
  public void testValidateForReplacement_negativeCapacityOrStock_throws() {
    // given
    Warehouse oldWarehouse = warehouse("ZWOLLE-001", 40, 10);
    Warehouse newWarehouse = warehouse("ZWOLLE-001", -40, -10);

    // when / then
    assertThrows(
        InvalidWarehouseRequestException.class,
        () -> validator.validateForReplacement(newWarehouse, oldWarehouse));
  }

  @Test
  public void testValidateForReplacement_compatible_doesNotThrow() {
    // given
    Warehouse oldWarehouse = warehouse("ZWOLLE-001", 40, 10);
    Warehouse newWarehouse = warehouse("ZWOLLE-001", 50, 10);

    // when / then
    assertDoesNotThrow(() -> validator.validateForReplacement(newWarehouse, oldWarehouse));
  }

  @Test
  public void testValidateForReplacement_capacityTooSmallForOldStock_throws() {
    // given
    Warehouse oldWarehouse = warehouse("ZWOLLE-001", 40, 30);
    Warehouse newWarehouse = warehouse("ZWOLLE-001", 20, 20);

    // when / then
    assertThrows(
        IncompatibleWarehouseReplacementException.class,
        () -> validator.validateForReplacement(newWarehouse, oldWarehouse));
  }

  @Test
  public void testValidateForReplacement_stockMismatch_throws() {
    // given
    Warehouse oldWarehouse = warehouse("ZWOLLE-001", 40, 10);
    Warehouse newWarehouse = warehouse("ZWOLLE-001", 40, 15);

    // when / then
    assertThrows(
        IncompatibleWarehouseReplacementException.class,
        () -> validator.validateForReplacement(newWarehouse, oldWarehouse));
  }
}

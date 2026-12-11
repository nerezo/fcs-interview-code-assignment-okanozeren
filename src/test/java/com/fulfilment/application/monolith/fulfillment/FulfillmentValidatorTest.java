package com.fulfilment.application.monolith.fulfillment;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.fulfillment.exceptions.ProductFulfillmentLimitExceededException;
import com.fulfilment.application.monolith.fulfillment.exceptions.StoreFulfillmentLimitExceededException;
import com.fulfilment.application.monolith.fulfillment.exceptions.WarehouseFulfillmentLimitExceededException;
import java.util.Set;
import org.junit.jupiter.api.Test;

public class FulfillmentValidatorTest {

  private final FulfillmentValidator validator = new FulfillmentValidator();

  @Test
  public void testValidate_withinAllLimits_doesNotThrow() {
    // given
    Set<Long> warehousesForProductInStore = Set.of(1L);
    Set<Long> warehousesForStore = Set.of(1L, 2L);
    Set<Long> productsForWarehouse = Set.of(10L, 20L);

    // when / then
    assertDoesNotThrow(
        () ->
            validator.validate(
                warehousesForProductInStore, warehousesForStore, productsForWarehouse, 3L, 30L));
  }

  @Test
  public void testValidate_sameWarehouseAlreadyCounted_doesNotThrow() {
    // given: warehouse 1 already fulfills this product in this store, re-adding it for a
    // different product must not be blocked by the per-product-per-store limit
    Set<Long> warehousesForProductInStore = Set.of(1L, 2L);
    Set<Long> warehousesForStore = Set.of(1L, 2L);
    Set<Long> productsForWarehouse = Set.of(10L);

    // when / then: candidate warehouse (1L) is already in both sets, so it can't push them over
    assertDoesNotThrow(
        () ->
            validator.validate(
                warehousesForProductInStore, warehousesForStore, productsForWarehouse, 1L, 20L));
  }

  @Test
  public void testValidate_productAlreadyHasTwoWarehouses_throws() {
    // given
    Set<Long> warehousesForProductInStore = Set.of(1L, 2L);

    // when / then
    assertThrows(
        ProductFulfillmentLimitExceededException.class,
        () -> validator.validate(warehousesForProductInStore, Set.of(), Set.of(), 3L, 30L));
  }

  @Test
  public void testValidate_storeAlreadyHasThreeWarehouses_throws() {
    // given
    Set<Long> warehousesForStore = Set.of(1L, 2L, 3L);

    // when / then
    assertThrows(
        StoreFulfillmentLimitExceededException.class,
        () -> validator.validate(Set.of(), warehousesForStore, Set.of(), 4L, 30L));
  }

  @Test
  public void testValidate_warehouseAlreadyHasFiveProducts_throws() {
    // given
    Set<Long> productsForWarehouse = Set.of(10L, 20L, 30L, 40L, 50L);

    // when / then
    assertThrows(
        WarehouseFulfillmentLimitExceededException.class,
        () -> validator.validate(Set.of(), Set.of(), productsForWarehouse, 3L, 60L));
  }
}

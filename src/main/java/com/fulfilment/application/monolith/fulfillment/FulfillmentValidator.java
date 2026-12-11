package com.fulfilment.application.monolith.fulfillment;

import com.fulfilment.application.monolith.fulfillment.exceptions.ProductFulfillmentLimitExceededException;
import com.fulfilment.application.monolith.fulfillment.exceptions.StoreFulfillmentLimitExceededException;
import com.fulfilment.application.monolith.fulfillment.exceptions.WarehouseFulfillmentLimitExceededException;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Set;

@ApplicationScoped
public class FulfillmentValidator {

  private static final int MAX_WAREHOUSES_PER_PRODUCT_PER_STORE = 2;
  private static final int MAX_WAREHOUSES_PER_STORE = 3;
  private static final int MAX_PRODUCTS_PER_WAREHOUSE = 5;

  public void validate(
      Set<Long> warehousesAlreadyFulfillingProductInStore,
      Set<Long> warehousesAlreadyFulfillingStore,
      Set<Long> productsAlreadyStockedByWarehouse,
      Long candidateWarehouseId,
      Long candidateProductId) {

    if (exceedsLimit(
        warehousesAlreadyFulfillingProductInStore,
        candidateWarehouseId,
        MAX_WAREHOUSES_PER_PRODUCT_PER_STORE)) {
      throw new ProductFulfillmentLimitExceededException(
          "Product already has "
              + MAX_WAREHOUSES_PER_PRODUCT_PER_STORE
              + " different warehouses fulfilling it for this store");
    }

    if (exceedsLimit(warehousesAlreadyFulfillingStore, candidateWarehouseId, MAX_WAREHOUSES_PER_STORE)) {
      throw new StoreFulfillmentLimitExceededException(
          "Store already has " + MAX_WAREHOUSES_PER_STORE + " different warehouses fulfilling it");
    }

    if (exceedsLimit(productsAlreadyStockedByWarehouse, candidateProductId, MAX_PRODUCTS_PER_WAREHOUSE)) {
      throw new WarehouseFulfillmentLimitExceededException(
          "Warehouse already stocks " + MAX_PRODUCTS_PER_WAREHOUSE + " different product types");
    }
  }

  private boolean exceedsLimit(Set<Long> existingIds, Long candidateId, int limit) {
    // if the candidate is already counted, adding it again doesn't grow the distinct count
    return !existingIds.contains(candidateId) && existingIds.size() >= limit;
  }
}

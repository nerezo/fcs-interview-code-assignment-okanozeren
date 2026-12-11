package com.fulfilment.application.monolith.allocation;

import com.fulfilment.application.monolith.allocation.exceptions.ProductAllocationLimitExceededException;
import com.fulfilment.application.monolith.allocation.exceptions.StoreAllocationLimitExceededException;
import com.fulfilment.application.monolith.allocation.exceptions.WarehouseAllocationLimitExceededException;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Set;

@ApplicationScoped
public class AllocationValidator {

  private static final int MAX_WAREHOUSES_PER_PRODUCT_PER_STORE = 2;
  private static final int MAX_WAREHOUSES_PER_STORE = 3;
  private static final int MAX_PRODUCTS_PER_WAREHOUSE = 5;

  public void validate(
      Set<Long> warehousesAlreadyServingProductInStore,
      Set<Long> warehousesAlreadyServingStore,
      Set<Long> productsAlreadyStockedByWarehouse,
      Long candidateWarehouseId,
      Long candidateProductId) {

    if (exceedsLimit(
        warehousesAlreadyServingProductInStore,
        candidateWarehouseId,
        MAX_WAREHOUSES_PER_PRODUCT_PER_STORE)) {
      throw new ProductAllocationLimitExceededException(
          "Product already has "
              + MAX_WAREHOUSES_PER_PRODUCT_PER_STORE
              + " different warehouses allocated to it for this store");
    }

    if (exceedsLimit(warehousesAlreadyServingStore, candidateWarehouseId, MAX_WAREHOUSES_PER_STORE)) {
      throw new StoreAllocationLimitExceededException(
          "Store already has " + MAX_WAREHOUSES_PER_STORE + " different warehouses allocated to it");
    }

    if (exceedsLimit(productsAlreadyStockedByWarehouse, candidateProductId, MAX_PRODUCTS_PER_WAREHOUSE)) {
      throw new WarehouseAllocationLimitExceededException(
          "Warehouse already stocks " + MAX_PRODUCTS_PER_WAREHOUSE + " different product types");
    }
  }

  private boolean exceedsLimit(Set<Long> existingIds, Long candidateId, int limit) {
    // if the candidate is already counted, adding it again doesn't grow the distinct count
    return !existingIds.contains(candidateId) && existingIds.size() >= limit;
  }
}

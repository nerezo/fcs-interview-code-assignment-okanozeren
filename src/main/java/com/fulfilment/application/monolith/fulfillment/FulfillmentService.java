package com.fulfilment.application.monolith.fulfillment;

import com.fulfilment.application.monolith.fulfillment.exceptions.FulfillmentAlreadyExistsException;
import com.fulfilment.application.monolith.products.ProductRepository;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@ApplicationScoped
public class FulfillmentService {

  @Inject ProductRepository productRepository;
  @Inject WarehouseRepository warehouseRepository;
  @Inject FulfillmentValidator fulfillmentValidator;

  @Transactional
  public FulfillmentAssociation create(Long storeId, Long productId, Long warehouseId) {
    if (Store.findById(storeId) == null) {
      throw new WebApplicationException("Store with id of " + storeId + " does not exist.", 404);
    }
    if (productRepository.findById(productId) == null) {
      throw new WebApplicationException("Product with id of " + productId + " does not exist.", 404);
    }

    DbWarehouse warehouse = warehouseRepository.findById(warehouseId);
    if (warehouse == null || warehouse.archivedAt != null) {
      throw new WebApplicationException(
          "Warehouse with id of " + warehouseId + " does not exist.", 404);
    }

    if (FulfillmentAssociation.count(
            "warehouseId = ?1 and productId = ?2 and storeId = ?3", warehouseId, productId, storeId)
        > 0) {
      throw new FulfillmentAlreadyExistsException(
          "Warehouse "
              + warehouseId
              + " is already fulfilling product "
              + productId
              + " for store "
              + storeId);
    }

    Set<Long> warehousesForProductInStore =
        distinct("productId = ?1 and storeId = ?2", a -> a.warehouseId, productId, storeId);
    Set<Long> warehousesForStore = distinct("storeId = ?1", a -> a.warehouseId, storeId);
    Set<Long> productsForWarehouse = distinct("warehouseId = ?1", a -> a.productId, warehouseId);

    fulfillmentValidator.validate(
        warehousesForProductInStore, warehousesForStore, productsForWarehouse, warehouseId, productId);

    var association = new FulfillmentAssociation(warehouseId, productId, storeId);
    association.persist();
    return association;
  }

  private Set<Long> distinct(
      String query, Function<FulfillmentAssociation, Long> idExtractor, Object... params) {
    return FulfillmentAssociation.<FulfillmentAssociation>find(query, params).list().stream()
        .map(idExtractor)
        .collect(Collectors.toSet());
  }
}

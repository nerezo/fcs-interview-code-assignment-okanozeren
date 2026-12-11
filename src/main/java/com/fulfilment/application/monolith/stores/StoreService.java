package com.fulfilment.application.monolith.stores;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class StoreService {

  @Transactional
  public Store create(Store store) {
    store.persist();
    return store;
  }

  @Transactional
  public Store update(Long id, Store updatedStore) {
    Store entity = Store.findById(id);
    if (entity == null) {
      return null;
    }

    entity.name = updatedStore.name;
    entity.quantityProductsInStock = updatedStore.quantityProductsInStock;
    return entity;
  }

  @Transactional
  public Store patch(Long id, StorePatchRequest request) {
    Store entity = Store.findById(id);
    if (entity == null) {
      return null;
    }

    if (request.name != null) {
      entity.name = request.name;
    }

    if (request.quantityProductsInStock != null) {
      entity.quantityProductsInStock = request.quantityProductsInStock;
    }

    return entity;
  }
}

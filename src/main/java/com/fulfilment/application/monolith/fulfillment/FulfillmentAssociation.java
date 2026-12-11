package com.fulfilment.application.monolith.fulfillment;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    uniqueConstraints =
        @UniqueConstraint(columnNames = {"warehouseId", "productId", "storeId"}))
public class FulfillmentAssociation extends PanacheEntity {

  public Long warehouseId;

  public Long productId;

  public Long storeId;

  public FulfillmentAssociation() {}

  public FulfillmentAssociation(Long warehouseId, Long productId, Long storeId) {
    this.warehouseId = warehouseId;
    this.productId = productId;
    this.storeId = storeId;
  }
}

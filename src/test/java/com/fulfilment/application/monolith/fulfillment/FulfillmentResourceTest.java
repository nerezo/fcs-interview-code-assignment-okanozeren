package com.fulfilment.application.monolith.fulfillment;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.products.ProductRepository;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class FulfillmentResourceTest {

  @Inject ProductRepository productRepository;
  @Inject WarehouseRepository warehouseRepository;

  // Fixtures bypass CreateWarehouseUseCase's own location rules on purpose: these tests exercise
  // the fulfillment limits, not the warehouse location limits already covered elsewhere.
  private Long newStore(String name) {
    return QuarkusTransaction.requiringNew()
        .call(
            () -> {
              var store = new Store(name);
              store.persist();
              return store.id;
            });
  }

  private Long newProduct(String name) {
    return QuarkusTransaction.requiringNew()
        .call(
            () -> {
              var product = new Product(name);
              productRepository.persist(product);
              return product.id;
            });
  }

  private Long newWarehouse(String businessUnitCode) {
    return QuarkusTransaction.requiringNew()
        .call(
            () -> {
              var warehouse = new Warehouse();
              warehouse.businessUnitCode = businessUnitCode;
              warehouse.location = "ZWOLLE-001";
              warehouse.capacity = 100;
              warehouse.stock = 0;
              warehouse.createdAt = LocalDateTime.now();
              warehouseRepository.create(warehouse);
              return warehouse.id;
            });
  }

  private void archive(Long warehouseId) {
    QuarkusTransaction.requiringNew()
        .run(() -> warehouseRepository.findById(warehouseId).archivedAt = LocalDateTime.now());
  }

  private static void associate(Long storeId, Long productId, Long warehouseId, int expectedStatus) {
    given()
        .contentType("application/json")
        .body(
            "{\"storeId\":"
                + storeId
                + ",\"productId\":"
                + productId
                + ",\"warehouseId\":"
                + warehouseId
                + "}")
        .when()
        .post("fulfillment")
        .then()
        .statusCode(expectedStatus);
  }

  @Test
  public void testCreate_happyPath_returns201() {
    // given
    Long storeId = newStore("FUL-STORE-1");
    Long productId = newProduct("FUL-PRODUCT-1");
    Long warehouseId = newWarehouse("MWH.FUL1");

    // when / then
    given()
        .contentType("application/json")
        .body(
            "{\"storeId\":"
                + storeId
                + ",\"productId\":"
                + productId
                + ",\"warehouseId\":"
                + warehouseId
                + "}")
        .when()
        .post("fulfillment")
        .then()
        .statusCode(201)
        .body(containsString("\"warehouseId\":" + warehouseId));
  }

  @Test
  public void testCreate_duplicate_returns409() {
    // given
    Long storeId = newStore("FUL-STORE-2");
    Long productId = newProduct("FUL-PRODUCT-2");
    Long warehouseId = newWarehouse("MWH.FUL2");

    // when / then
    associate(storeId, productId, warehouseId, 201);
    associate(storeId, productId, warehouseId, 409);
  }

  @Test
  public void testCreate_nonExistingStore_returns404() {
    // given
    Long productId = newProduct("FUL-PRODUCT-3");
    Long warehouseId = newWarehouse("MWH.FUL3");

    // when / then
    associate(999999L, productId, warehouseId, 404);
  }

  @Test
  public void testCreate_nonExistingProduct_returns404() {
    // given
    Long storeId = newStore("FUL-STORE-4");
    Long warehouseId = newWarehouse("MWH.FUL4");

    // when / then
    associate(storeId, 999999L, warehouseId, 404);
  }

  @Test
  public void testCreate_nonExistingWarehouse_returns404() {
    // given
    Long storeId = newStore("FUL-STORE-5");
    Long productId = newProduct("FUL-PRODUCT-5");

    // when / then
    associate(storeId, productId, 999999L, 404);
  }

  @Test
  public void testCreate_archivedWarehouse_returns404() {
    // given
    Long storeId = newStore("FUL-STORE-6");
    Long productId = newProduct("FUL-PRODUCT-6");
    Long warehouseId = newWarehouse("MWH.FUL6");
    archive(warehouseId);

    // when / then
    associate(storeId, productId, warehouseId, 404);
  }

  @Test
  public void testCreate_thirdWarehouseForSameProductAndStore_returns409() {
    // given: product already fulfilled by 2 different warehouses for this store
    Long storeId = newStore("FUL-STORE-7");
    Long productId = newProduct("FUL-PRODUCT-7");
    Long w1 = newWarehouse("MWH.FUL7A");
    Long w2 = newWarehouse("MWH.FUL7B");
    Long w3 = newWarehouse("MWH.FUL7C");
    associate(storeId, productId, w1, 201);
    associate(storeId, productId, w2, 201);

    // when / then: a 3rd distinct warehouse for the same product+store is rejected
    associate(storeId, productId, w3, 409);
  }

  @Test
  public void testCreate_fourthWarehouseForSameStore_returns409() {
    // given: store already fulfilled by 3 different warehouses (each for a different product)
    Long storeId = newStore("FUL-STORE-8");
    Long p1 = newProduct("FUL-PRODUCT-8A");
    Long p2 = newProduct("FUL-PRODUCT-8B");
    Long p3 = newProduct("FUL-PRODUCT-8C");
    Long p4 = newProduct("FUL-PRODUCT-8D");
    Long w1 = newWarehouse("MWH.FUL8A");
    Long w2 = newWarehouse("MWH.FUL8B");
    Long w3 = newWarehouse("MWH.FUL8C");
    Long w4 = newWarehouse("MWH.FUL8D");
    associate(storeId, p1, w1, 201);
    associate(storeId, p2, w2, 201);
    associate(storeId, p3, w3, 201);

    // when / then: a 4th distinct warehouse for the same store is rejected
    associate(storeId, p4, w4, 409);
  }

  @Test
  public void testCreate_sixthProductForSameWarehouse_returns409() {
    // given: warehouse already stocks 5 different product types
    Long storeId = newStore("FUL-STORE-9");
    Long warehouseId = newWarehouse("MWH.FUL9");
    for (int i = 1; i <= 5; i++) {
      associate(storeId, newProduct("FUL-PRODUCT-9-" + i), warehouseId, 201);
    }

    // when / then: a 6th distinct product for the same warehouse is rejected
    associate(storeId, newProduct("FUL-PRODUCT-9-6"), warehouseId, 409);
  }
}

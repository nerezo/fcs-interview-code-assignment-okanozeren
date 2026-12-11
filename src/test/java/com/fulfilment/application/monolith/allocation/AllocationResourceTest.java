package com.fulfilment.application.monolith.allocation;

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
public class AllocationResourceTest {

  @Inject ProductRepository productRepository;
  @Inject WarehouseRepository warehouseRepository;

  // Fixtures bypass CreateWarehouseUseCase's own location rules on purpose: these tests exercise
  // the allocation limits, not the warehouse location limits already covered elsewhere.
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
        .post("allocation")
        .then()
        .statusCode(expectedStatus);
  }

  @Test
  public void testCreate_happyPath_returns201() {
    // given
    Long storeId = newStore("ALC-STORE-1");
    Long productId = newProduct("ALC-PRODUCT-1");
    Long warehouseId = newWarehouse("MWH.ALC1");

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
        .post("allocation")
        .then()
        .statusCode(201)
        .body(containsString("\"warehouseId\":" + warehouseId));
  }

  @Test
  public void testCreate_missingFields_returns400InsteadOf500() {
    // when / then
    given()
        .contentType("application/json")
        .body("{}")
        .when()
        .post("allocation")
        .then()
        .statusCode(400);
  }

  @Test
  public void testCreate_duplicate_returns409() {
    // given
    Long storeId = newStore("ALC-STORE-2");
    Long productId = newProduct("ALC-PRODUCT-2");
    Long warehouseId = newWarehouse("MWH.ALC2");

    // when / then
    associate(storeId, productId, warehouseId, 201);
    associate(storeId, productId, warehouseId, 409);
  }

  @Test
  public void testCreate_nonExistingStore_returns404() {
    // given
    Long productId = newProduct("ALC-PRODUCT-3");
    Long warehouseId = newWarehouse("MWH.ALC3");

    // when / then
    associate(999999L, productId, warehouseId, 404);
  }

  @Test
  public void testCreate_nonExistingProduct_returns404() {
    // given
    Long storeId = newStore("ALC-STORE-4");
    Long warehouseId = newWarehouse("MWH.ALC4");

    // when / then
    associate(storeId, 999999L, warehouseId, 404);
  }

  @Test
  public void testCreate_nonExistingWarehouse_returns404() {
    // given
    Long storeId = newStore("ALC-STORE-5");
    Long productId = newProduct("ALC-PRODUCT-5");

    // when / then
    associate(storeId, productId, 999999L, 404);
  }

  @Test
  public void testCreate_archivedWarehouse_returns404() {
    // given
    Long storeId = newStore("ALC-STORE-6");
    Long productId = newProduct("ALC-PRODUCT-6");
    Long warehouseId = newWarehouse("MWH.ALC6");
    archive(warehouseId);

    // when / then
    associate(storeId, productId, warehouseId, 404);
  }

  @Test
  public void testCreate_thirdWarehouseForSameProductAndStore_returns409() {
    // given: product already allocated to 2 different warehouses for this store
    Long storeId = newStore("ALC-STORE-7");
    Long productId = newProduct("ALC-PRODUCT-7");
    Long w1 = newWarehouse("MWH.ALC7A");
    Long w2 = newWarehouse("MWH.ALC7B");
    Long w3 = newWarehouse("MWH.ALC7C");
    associate(storeId, productId, w1, 201);
    associate(storeId, productId, w2, 201);

    // when / then: a 3rd distinct warehouse for the same product+store is rejected
    associate(storeId, productId, w3, 409);
  }

  @Test
  public void testCreate_fourthWarehouseForSameStore_returns409() {
    // given: store already allocated to 3 different warehouses (each for a different product)
    Long storeId = newStore("ALC-STORE-8");
    Long p1 = newProduct("ALC-PRODUCT-8A");
    Long p2 = newProduct("ALC-PRODUCT-8B");
    Long p3 = newProduct("ALC-PRODUCT-8C");
    Long p4 = newProduct("ALC-PRODUCT-8D");
    Long w1 = newWarehouse("MWH.ALC8A");
    Long w2 = newWarehouse("MWH.ALC8B");
    Long w3 = newWarehouse("MWH.ALC8C");
    Long w4 = newWarehouse("MWH.ALC8D");
    associate(storeId, p1, w1, 201);
    associate(storeId, p2, w2, 201);
    associate(storeId, p3, w3, 201);

    // when / then: a 4th distinct warehouse for the same store is rejected
    associate(storeId, p4, w4, 409);
  }

  @Test
  public void testCreate_sixthProductForSameWarehouse_returns409() {
    // given: warehouse already stocks 5 different product types
    Long storeId = newStore("ALC-STORE-9");
    Long warehouseId = newWarehouse("MWH.ALC9");
    for (int i = 1; i <= 5; i++) {
      associate(storeId, newProduct("ALC-PRODUCT-9-" + i), warehouseId, 201);
    }

    // when / then: a 6th distinct product for the same warehouse is rejected
    associate(storeId, newProduct("ALC-PRODUCT-9-6"), warehouseId, 409);
  }
}

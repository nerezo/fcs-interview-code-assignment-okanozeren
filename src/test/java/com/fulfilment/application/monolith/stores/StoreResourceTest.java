package com.fulfilment.application.monolith.stores;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class StoreResourceTest {

  @InjectMock LegacyStoreManagerGateway legacyStoreManagerGateway;

  @Inject StoreService storeService;

  @Test
  public void testCreateStore_persistsAndThenCallsLegacyGateway() {
    // when
    given()
        .contentType("application/json")
        .body("{\"name\":\"UTRECHT\",\"quantityProductsInStock\":7}")
        .when()
        .post("store")
        .then()
        // then
        .statusCode(201)
        .body(containsString("UTRECHT"));

    verify(legacyStoreManagerGateway).createStoreOnLegacySystem(any());
  }

  @Test
  public void testCreateStore_whenLegacyGatewayFails_storeIsStillCommitted() {
    // given
    doThrow(new RuntimeException("legacy system unreachable"))
        .when(legacyStoreManagerGateway)
        .createStoreOnLegacySystem(any());

    // when
    given()
        .contentType("application/json")
        .body("{\"name\":\"GRONINGEN\",\"quantityProductsInStock\":2}")
        .when()
        .post("store")
        .then()
        .statusCode(500);

    // then: the store was already committed before the (failing) legacy call, so it must still
    // exist
    given().when().get("store").then().statusCode(200).body(containsString("GRONINGEN"));
  }

  @Test
  public void testCreateStore_missingName_returns422() {
    // when
    given()
        .contentType("application/json")
        .body("{\"quantityProductsInStock\":1}")
        .when()
        .post("store")
        .then()
        // then
        .statusCode(422);

    verify(legacyStoreManagerGateway, never()).createStoreOnLegacySystem(any());
  }

  @Test
  public void testCreateStore_withIdSet_returns422() {
    // when
    given()
        .contentType("application/json")
        .body("{\"id\":999,\"name\":\"INVALID\",\"quantityProductsInStock\":1}")
        .when()
        .post("store")
        .then()
        // then
        .statusCode(422);

    verify(legacyStoreManagerGateway, never()).createStoreOnLegacySystem(any());
  }

  @Test
  public void testUpdateStore_nonExisting_returns404AndNeverCallsLegacyGateway() {
    // when
    given()
        .contentType("application/json")
        .body("{\"name\":\"DOES-NOT-EXIST\",\"quantityProductsInStock\":1}")
        .when()
        .put("store/999999")
        .then()
        // then
        .statusCode(404);

    verify(legacyStoreManagerGateway, never()).updateStoreOnLegacySystem(any());
  }

  @Test
  public void testUpdateStore_missingName_returns422() {
    // when
    given()
        .contentType("application/json")
        .body("{\"quantityProductsInStock\":1}")
        .when()
        .put("store/1")
        .then()
        // then
        .statusCode(422);
  }

  @Test
  public void testUpdateStore_existing_persistsAndThenCallsLegacyGateway() {
    // given
    Store store = storeService.create(new Store("AMSTERDAM-CENTRUM"));

    // when
    given()
        .contentType("application/json")
        .body("{\"name\":\"AMSTERDAM-CENTRUM-RENAMED\",\"quantityProductsInStock\":9}")
        .when()
        .put("store/" + store.id)
        .then()
        // then
        .statusCode(200)
        .body(containsString("AMSTERDAM-CENTRUM-RENAMED"));

    verify(legacyStoreManagerGateway).updateStoreOnLegacySystem(any());
  }

  @Test
  public void testPatchStore_onlyStockProvided_updatesStockToZeroAndKeepsName() {
    // given
    Store newStore = new Store("DELFT");
    newStore.quantityProductsInStock = 5;
    Store store = storeService.create(newStore);

    // when: a partial patch that only sets stock to zero, without sending a name
    Store patched =
        given()
            .contentType("application/json")
            .body("{\"quantityProductsInStock\":0}")
            .when()
            .patch("store/" + store.id)
            .then()
            // then: the name is untouched and the stock is genuinely set to zero
            .statusCode(200)
            .extract()
            .as(Store.class);

    assertEquals("DELFT", patched.name);
    assertEquals(0, patched.quantityProductsInStock);
    verify(legacyStoreManagerGateway).updateStoreOnLegacySystem(any());
  }

  @Test
  public void testPatchStore_onlyNameProvided_updatesNameAndKeepsStock() {
    // given
    Store newStore = new Store("LEIDEN");
    newStore.quantityProductsInStock = 3;
    Store store = storeService.create(newStore);

    // when: a partial patch that only renames, without sending a stock value
    Store patched =
        given()
            .contentType("application/json")
            .body("{\"name\":\"LEIDEN-CENTRUM\"}")
            .when()
            .patch("store/" + store.id)
            .then()
            // then: the stock is untouched and the name is updated
            .statusCode(200)
            .extract()
            .as(Store.class);

    assertEquals("LEIDEN-CENTRUM", patched.name);
    assertEquals(3, patched.quantityProductsInStock);
  }

  @Test
  public void testPatchStore_nonExisting_returns404AndNeverCallsLegacyGateway() {
    // when
    given()
        .contentType("application/json")
        .body("{\"name\":\"DOES-NOT-EXIST\"}")
        .when()
        .patch("store/999999")
        .then()
        // then
        .statusCode(404);

    verify(legacyStoreManagerGateway, never()).updateStoreOnLegacySystem(any());
  }
}

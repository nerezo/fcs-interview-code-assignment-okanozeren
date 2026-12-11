package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class WarehouseResourceTest {

  @Test
  public void testCreateWarehouse_thenGetById_thenArchive() {
    final String path = "warehouse";

    // when: creating a new warehouse at a location with free capacity
    String id =
        given()
            .contentType("application/json")
            .body("{\"businessUnitCode\":\"MWH.100\",\"location\":\"HELMOND-001\",\"capacity\":10,\"stock\":5}")
            .when()
            .post(path)
            .then()
            .statusCode(200)
            .body(containsString("MWH.100"))
            .extract()
            .path("id");

    // then: it can be fetched and archived by its numeric id

    given().when().get(path + "/" + id).then().statusCode(200).body(containsString("MWH.100"));

    given().when().delete(path + "/" + id).then().statusCode(204);

    // archiving it again must fail: it is no longer active
    given().when().delete(path + "/" + id).then().statusCode(404);
  }

  @Test
  public void testCreateWarehouse_businessUnitCodeAlreadyInUse_returns409() {
    given()
        .contentType("application/json")
        .body("{\"businessUnitCode\":\"MWH.001\",\"location\":\"HELMOND-001\",\"capacity\":10,\"stock\":5}")
        .when()
        .post("warehouse")
        .then()
        .statusCode(409);
  }

  @Test
  public void testCreateWarehouse_unknownLocation_returns400() {
    given()
        .contentType("application/json")
        .body(
            "{\"businessUnitCode\":\"MWH.101\",\"location\":\"NOWHERE-001\",\"capacity\":10,\"stock\":5}")
        .when()
        .post("warehouse")
        .then()
        .statusCode(400);
  }

  @Test
  public void testArchiveWarehouse_nonExisting_returns404() {
    given().when().delete("warehouse/999999").then().statusCode(404);
  }

  @Test
  public void testGetWarehouse_nonExisting_returns404() {
    given().when().get("warehouse/999999").then().statusCode(404);
  }

  @Test
  public void testReplaceWarehouse_compatible_archivesOldAndCreatesNewWithSameCode() {
    // given: EINDHOVEN-001 (capacity 70, 2 warehouses max) is free, replace MWH.023 (TILBURG-001)
    // into it so the old location's slot is freed and reused independently
    given()
        .contentType("application/json")
        .body("{\"businessUnitCode\":\"MWH.023\",\"location\":\"EINDHOVEN-001\",\"capacity\":30,\"stock\":27}")
        .when()
        .post("warehouse/MWH.023/replacement")
        .then()
        .statusCode(200)
        .body(containsString("EINDHOVEN-001"));

    // then: a new active MWH.023 exists at the new location
    given()
        .when()
        .get("warehouse")
        .then()
        .statusCode(200)
        .body(containsString("MWH.023"), containsString("EINDHOVEN-001"));
  }

  @Test
  public void testReplaceWarehouse_missingCapacityAndStock_returns400InsteadOf500() {
    given()
        .contentType("application/json")
        .body("{\"businessUnitCode\":\"MWH.001\",\"location\":\"ZWOLLE-001\"}")
        .when()
        .post("warehouse/MWH.001/replacement")
        .then()
        .statusCode(400);
  }

  @Test
  public void testCreateWarehouse_negativeCapacity_returns400() {
    given()
        .contentType("application/json")
        .body("{\"businessUnitCode\":\"MWH.102\",\"location\":\"HELMOND-001\",\"capacity\":-5,\"stock\":-10}")
        .when()
        .post("warehouse")
        .then()
        .statusCode(400);
  }

  @Test
  public void testReplaceWarehouse_stockMismatch_returns409() {
    given()
        .contentType("application/json")
        .body("{\"businessUnitCode\":\"MWH.012\",\"location\":\"AMSTERDAM-001\",\"capacity\":50,\"stock\":40}")
        .when()
        .post("warehouse/MWH.012/replacement")
        .then()
        .statusCode(409);
  }

  @Test
  public void testReplaceWarehouse_nonExistingCode_returns404() {
    given()
        .contentType("application/json")
        .body("{\"businessUnitCode\":\"MWH.999\",\"location\":\"AMSTERDAM-001\",\"capacity\":50,\"stock\":5}")
        .when()
        .post("warehouse/MWH.999/replacement")
        .then()
        .statusCode(404);
  }
}

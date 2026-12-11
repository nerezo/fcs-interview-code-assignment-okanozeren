package com.fulfilment.application.monolith;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class HealthCheckTest {

  @Test
  public void testHealthEndpoint_returnsUp() {
    given().when().get("/q/health").then().statusCode(200).body(containsString("\"status\": \"UP\""));
  }

  @Test
  public void testLivenessEndpoint_returnsUp() {
    given().when().get("/q/health/live").then().statusCode(200).body(containsString("\"status\": \"UP\""));
  }

  @Test
  public void testReadinessEndpoint_returnsUp() {
    given().when().get("/q/health/ready").then().statusCode(200).body(containsString("\"status\": \"UP\""));
  }
}

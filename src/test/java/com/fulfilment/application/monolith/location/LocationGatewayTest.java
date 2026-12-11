package com.fulfilment.application.monolith.location;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import java.util.Optional;
import org.junit.jupiter.api.Test;

public class LocationGatewayTest {

  private final LocationGateway locationGateway = new LocationGateway();

  @Test
  public void testWhenResolveExistingLocationShouldReturn() {
    // when
    Optional<Location> location = locationGateway.resolveByIdentifier("ZWOLLE-001");

    // then
    assertTrue(location.isPresent());
    assertEquals("ZWOLLE-001", location.get().identification);
    assertEquals(1, location.get().maxNumberOfWarehouses);
    assertEquals(40, location.get().maxCapacity);
  }

  @Test
  public void testWhenResolveNonExistingLocationShouldReturnEmpty() {
    // when
    Optional<Location> location = locationGateway.resolveByIdentifier("NON-EXISTING-LOCATION");

    // then
    assertTrue(location.isEmpty());
  }
}

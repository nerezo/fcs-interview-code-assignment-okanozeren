package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.domain.exceptions.BusinessUnitCodeAlreadyInUseException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.IncompatibleWarehouseReplacementException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.InvalidLocationException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.InvalidWarehouseRequestException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.LocationCapacityExceededException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.MaxWarehousesPerLocationExceededException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseDomainException;
import com.fulfilment.application.monolith.warehouses.domain.exceptions.WarehouseNotFoundException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;
import org.jboss.logging.Logger;

@Provider
public class WarehouseExceptionMapper implements ExceptionMapper<WarehouseDomainException> {

  private static final Logger LOGGER = Logger.getLogger(WarehouseExceptionMapper.class);

  @Override
  public Response toResponse(WarehouseDomainException exception) {
    int status = statusFor(exception);
    LOGGER.warn("Rejected warehouse request: " + exception.getMessage());
    return Response.status(status).entity(Map.of("error", exception.getMessage())).build();
  }

  private int statusFor(WarehouseDomainException exception) {
    if (exception instanceof WarehouseNotFoundException) {
      return 404; // HTTP-404 - Not Found
    }
    if (exception instanceof InvalidWarehouseRequestException
        || exception instanceof InvalidLocationException) {
      return 400; // HTTP-400 - Bad Request
    }
    if (exception instanceof BusinessUnitCodeAlreadyInUseException
        || exception instanceof MaxWarehousesPerLocationExceededException
        || exception instanceof LocationCapacityExceededException
        || exception instanceof IncompatibleWarehouseReplacementException) {
      return 409; // HTTP-409 - Conflict
    }
    return 500; // HTTP-500 - Internal Server Error
  }
}

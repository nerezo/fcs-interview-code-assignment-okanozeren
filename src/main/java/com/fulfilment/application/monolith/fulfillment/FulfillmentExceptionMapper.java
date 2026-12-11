package com.fulfilment.application.monolith.fulfillment;

import com.fulfilment.application.monolith.fulfillment.exceptions.FulfillmentException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;

@Provider
public class FulfillmentExceptionMapper implements ExceptionMapper<FulfillmentException> {

  @Override
  public Response toResponse(FulfillmentException exception) {
    return Response.status(409).entity(Map.of("error", exception.getMessage())).build();
  }
}

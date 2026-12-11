package com.fulfilment.application.monolith.allocation;

import com.fulfilment.application.monolith.allocation.exceptions.AllocationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;

@Provider
public class AllocationExceptionMapper implements ExceptionMapper<AllocationException> {

  @Override
  public Response toResponse(AllocationException exception) {
    return Response.status(409).entity(Map.of("error", exception.getMessage())).build();
  }
}

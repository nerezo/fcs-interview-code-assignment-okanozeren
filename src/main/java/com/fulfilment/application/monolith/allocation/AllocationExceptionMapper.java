package com.fulfilment.application.monolith.allocation;

import com.fulfilment.application.monolith.allocation.exceptions.AllocationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;
import org.jboss.logging.Logger;

@Provider
public class AllocationExceptionMapper implements ExceptionMapper<AllocationException> {

  private static final Logger LOGGER = Logger.getLogger(AllocationExceptionMapper.class);

  @Override
  public Response toResponse(AllocationException exception) {
    LOGGER.warn("Rejected allocation request: " + exception.getMessage());
    return Response.status(409).entity(Map.of("error", exception.getMessage())).build();
  }
}

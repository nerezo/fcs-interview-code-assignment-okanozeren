package com.fulfilment.application.monolith.allocation;

import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("allocation")
@ApplicationScoped
@Produces("application/json")
@Consumes("application/json")
public class AllocationResource {

  @Inject AllocationService allocationService;

  @GET
  public List<Allocation> get() {
    return Allocation.listAll(Sort.by("id"));
  }

  @POST
  public Response create(Allocation request) {
    if (request.id != null) {
      throw new WebApplicationException("Id was invalidly set on request.", 422);
    }
    if (request.storeId == null || request.productId == null || request.warehouseId == null) {
      throw new WebApplicationException(
          "storeId, productId and warehouseId are all required.", 400);
    }

    Allocation created = allocationService.create(request.storeId, request.productId, request.warehouseId);

    return Response.ok(created).status(201).build();
  }

  @DELETE
  @Path("{id}")
  @Transactional
  public Response delete(Long id) {
    Allocation entity = Allocation.findById(id);
    if (entity == null) {
      throw new WebApplicationException("Allocation with id of " + id + " does not exist.", 404);
    }
    entity.delete();
    return Response.status(204).build();
  }
}

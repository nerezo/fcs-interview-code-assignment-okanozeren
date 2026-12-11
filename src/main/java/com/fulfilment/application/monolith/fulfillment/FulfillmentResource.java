package com.fulfilment.application.monolith.fulfillment;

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

@Path("fulfillment")
@ApplicationScoped
@Produces("application/json")
@Consumes("application/json")
public class FulfillmentResource {

  @Inject FulfillmentService fulfillmentService;

  @GET
  public List<FulfillmentAssociation> get() {
    return FulfillmentAssociation.listAll(Sort.by("id"));
  }

  @POST
  public Response create(FulfillmentAssociation request) {
    if (request.id != null) {
      throw new WebApplicationException("Id was invalidly set on request.", 422);
    }

    FulfillmentAssociation created =
        fulfillmentService.create(request.storeId, request.productId, request.warehouseId);

    return Response.ok(created).status(201).build();
  }

  @DELETE
  @Path("{id}")
  @Transactional
  public Response delete(Long id) {
    FulfillmentAssociation entity = FulfillmentAssociation.findById(id);
    if (entity == null) {
      throw new WebApplicationException("Fulfillment association with id of " + id + " does not exist.", 404);
    }
    entity.delete();
    return Response.status(204).build();
  }
}

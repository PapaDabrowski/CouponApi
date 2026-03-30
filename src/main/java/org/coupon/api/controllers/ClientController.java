package org.coupon.api.controllers;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.coupon.api.dto.Client;
import org.coupon.api.services.ClientService;

@Path("v1/client")
public class ClientController {

    @Inject
    private ClientService clientService;

    @GET
    @Path("/{nickname}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getClient(
            @Valid @PathParam("nickname") String nickname
    ) {
        Client client = clientService.getClient(nickname);
        if (client == null) {
            return Response
                    .status(Response.Status.NOT_FOUND)
                    .entity("Client not found")
                    .build();
        }

        return Response.ok().entity(client).build();
    }


    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response registerClient(
            @Valid Client client
    ) {
        if (client == null) {
            return Response
                    .status(Response.Status.BAD_REQUEST)
                    .entity("Invalid content")
                    .build();
        }
        String clientId = clientService.registerClient(client);
        if (clientId == null) {
            return Response
                    .status(Response.Status.CONFLICT)
                    .entity("Client has already exist or invalid data")
                    .build();
        }
        return Response.ok().entity(client).build();
    }
}

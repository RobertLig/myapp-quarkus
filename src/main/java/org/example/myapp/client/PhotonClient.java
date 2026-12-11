package org.example.myapp.client;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "photon-api")
@Produces(MediaType.APPLICATION_JSON)
public interface PhotonClient {

    @GET
    @Path("/api")
    JsonNode search(
            @QueryParam("q") String query,
            @QueryParam("limit") int limit,
            @QueryParam("lang") String language
    );

    @GET
    @Path("/reverse")
    JsonNode reverse(
            @QueryParam("lat") double latitude,
            @QueryParam("lon") double longitude,
            @QueryParam("lang") String language
    );
}

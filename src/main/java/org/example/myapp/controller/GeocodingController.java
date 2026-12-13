package org.example.myapp.controller;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.example.myapp.client.PhotonClient;
import org.jboss.logging.Logger;

import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

@Path("/geocoding")
public class GeocodingController {
    private static final Logger LOG = Logger.getLogger(GeocodingController.class);
    private static final int MAX_QUERY_LENGTH = 120;
    private static final Set<String> LANGUAGES = Set.of("de", "en", "fr");

    @Inject
    @RestClient
    PhotonClient photonClient;

    @GET
    public Response search(@QueryParam("q") String query,
                           @QueryParam("lang") String language) {
        if (query == null || query.isBlank() || query.length() > MAX_QUERY_LENGTH) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        return proxy(() -> photonClient.search(query, 6, normalizeLanguage(language)));
    }

    @GET
    @Path("/reverse")
    public Response reverse(@QueryParam("lat") Double latitude,
                            @QueryParam("lon") Double longitude,
                            @QueryParam("lang") String language) {
        if (latitude == null || longitude == null
                || !Double.isFinite(latitude) || !Double.isFinite(longitude)
                || latitude < -90 || latitude > 90
                || longitude < -180 || longitude > 180) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        return proxy(() -> photonClient.reverse(latitude, longitude, normalizeLanguage(language)));
    }

    private Response proxy(Supplier<JsonNode> request) {
        try {
            return Response.ok(request.get()).build();
        } catch (ProcessingException | WebApplicationException failure) {
            LOG.warn("Photon geocoding request failed", failure);
            return Response.status(Response.Status.BAD_GATEWAY)
                    .type(MediaType.APPLICATION_JSON_TYPE)
                    .entity(Map.of("error",
                            "Location provider is unavailable; check PHOTON_API_URL and backend outbound connectivity."))
                    .build();
        }
    }

    private String normalizeLanguage(String language) {
        return language != null && LANGUAGES.contains(language) ? language : "default";
    }
}

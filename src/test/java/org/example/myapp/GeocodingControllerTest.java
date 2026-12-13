package org.example.myapp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.example.myapp.client.PhotonClient;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@QuarkusTest
class GeocodingControllerTest {
    @InjectMock
    @RestClient
    PhotonClient photonClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void searchesPhotonThroughTheBackend() throws Exception {
        JsonNode response = objectMapper.readTree("""
                {"features":[{"properties":{"name":"Rog"}}]}
                """);
        when(photonClient.search("rog", 6, "en")).thenReturn(response);

        given()
                .queryParam("q", "rog")
                .queryParam("lang", "en")
                .when()
                .get("/geocoding")
                .then()
                .statusCode(200)
                .contentType(MediaType.APPLICATION_JSON)
                .body("features[0].properties.name", equalTo("Rog"));

        verify(photonClient).search("rog", 6, "en");
    }

    @Test
    void reverseGeocodesThroughTheBackend() throws Exception {
        JsonNode response = objectMapper.readTree("""
                {"features":[{"properties":{"name":"Berlin"}}]}
                """);
        when(photonClient.reverse(52.51, 13.41, "de")).thenReturn(response);

        given()
                .queryParam("lat", 52.51)
                .queryParam("lon", 13.41)
                .queryParam("lang", "de")
                .when()
                .get("/geocoding/reverse")
                .then()
                .statusCode(200)
                .body("features[0].properties.name", equalTo("Berlin"));
    }

    @Test
    void rejectsInvalidSearchAndCoordinates() {
        given().queryParam("q", " ").when().get("/geocoding").then().statusCode(400);
        given().queryParam("lat", 91).queryParam("lon", 0)
                .when().get("/geocoding/reverse").then().statusCode(400);
    }

    @Test
    void returnsBadGatewayWhenPhotonIsUnavailable() {
        when(photonClient.search("rog", 6, "default"))
                .thenThrow(new jakarta.ws.rs.ProcessingException("connection failed"));

        given()
                .queryParam("q", "rog")
                .when()
                .get("/geocoding")
                .then()
                .statusCode(502)
                .body("error", equalTo(
                        "Location provider is unavailable; check PHOTON_API_URL and backend outbound connectivity."));
    }
}

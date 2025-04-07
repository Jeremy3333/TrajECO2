package com.example.trajeco.controller;

import com.example.trajeco.dto.AddressDTO;
import com.example.trajeco.dto.GeoCoordsResponseDTO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;


@RestController
@RequestMapping("/map")
public class MapController {

    Logger logger = LoggerFactory.getLogger(MapController.class);

    private final HttpClient httpClient;

    // Constructor for dependency injection
    public MapController(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    // Default constructor with default HttpClient
    public MapController() {
        this(HttpClient.newHttpClient());
    }

    /**
     * Get the geographical coordinates of an address.
     * @param adresses addressDTO containing the address
     * @return ResponseEntity with the coordinates or an error response
     */
    @GetMapping(value = "geoCoords")
    public ResponseEntity<GeoCoordsResponseDTO> geoCoords(
            @RequestBody AddressDTO adresses
    ) {
        if (adresses == null || adresses.address() == null || adresses.address().trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        String addressUrl = URLEncoder.encode(adresses.address(), StandardCharsets.UTF_8);
        String url = "https://nominatim.openstreetmap.org/search?&format=json&limit=1&q=" + addressUrl;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .method("GET", HttpRequest.BodyPublishers.noBody())
                .build();

        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            logger.error("Error sending HTTP request: {}", e.getMessage());

            // For InterruptedException, preserve the interrupt status
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }

            return ResponseEntity.internalServerError().build();
        }
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root;
        try {
            root = mapper.readTree(response.body());
        } catch (IOException e) {
            logger.error("there has been an IOException {}", e.getMessage());
            return ResponseEntity.status(500).build();
        }
        JsonNode firstResult;

        if (root.isArray() && !root.isEmpty()) {
            firstResult = root.get(0);
        } else {
            return ResponseEntity.status(404).build();
        }
        String lat = firstResult.get("lat").asText();
        String lon = firstResult.get("lon").asText();
        String name = firstResult.get("name").asText();
        String display_name = firstResult.get("display_name").asText();


        return ResponseEntity.ok(new GeoCoordsResponseDTO(lat, lon, name, display_name));
    }
}

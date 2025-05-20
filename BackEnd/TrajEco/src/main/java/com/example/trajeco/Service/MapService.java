package com.example.trajeco.Service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.trajeco.dto.addressDTO;
import com.example.trajeco.dto.directionsRequestDto;
import com.example.trajeco.dto.directionsResponseDto;
import com.example.trajeco.dto.geoCoordsResponseDTO;
import com.example.trajeco.util.EmissionProvider;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.github.cdimascio.dotenv.Dotenv;

@Service
public class MapService {
    private final HttpClient httpClient;
    private final String googleMapsApiKey;
    protected final EmissionProvider emissionProvider;
    private final String NO_STEPS_FOUND_ERROR = "No steps found in the first leg.";

    public MapService(EmissionProvider emissionProvider, HttpClient p_httpClient) {
        this.emissionProvider = emissionProvider;
        this.httpClient = p_httpClient;
        Dotenv dotenv = Dotenv.load();
        this.googleMapsApiKey = dotenv.get("GOOGLE_MAPS_API_KEY");
    }

    public MapService() {
        this(new EmissionProvider(), HttpClient.newHttpClient());
    }

    public ResponseEntity<geoCoordsResponseDTO> getGeoCoordinates(addressDTO adresses) {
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
            System.err.println("Error sending HTTP request: " + e.getMessage());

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
            System.err.println("There has been an IOException: " + e.getMessage());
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
        String name = firstResult.has("name") ? firstResult.get("name").asText() : null;
        String display_name = firstResult.get("display_name").asText();

        return ResponseEntity.ok(new geoCoordsResponseDTO(lat, lon, name, display_name));
    }

    public directionsResponseDto getDirection(directionsRequestDto requestDTO) throws IOException, InterruptedException, IllegalArgumentException {
        if (requestDTO == null || requestDTO.point1() == null || requestDTO.point2() == null || requestDTO.mode() == null) {
            throw new IllegalArgumentException("Request DTO or points cannot be null.");
        }
        String placeOne = requestDTO.point1();
        String placeTwo = requestDTO.point2();
        String transportMode = requestDTO.mode();
        String transitMode = requestDTO.transitMode(); // Optional, can be null

        // Validate input parameters
        placeOne = placeOne.replace(" ", "_");
        placeTwo = placeTwo.replace(" ", "_");

        // Ensure transportMode is valid
        final Set<String> ALLOWED_TRANSPORT_MODES = Set.of("transit", "bicycling", "walking", "driving");
        final String VALID_MODES_STRING = "Transit, Bicycling, Walking, Driving";
        if (!ALLOWED_TRANSPORT_MODES.contains(transportMode)) {
            throw new IllegalArgumentException("Invalid transport mode. Allowed values are: " + VALID_MODES_STRING);
        }

        // Check if transitMode is provided and valid
        if (transportMode.equalsIgnoreCase("transit") && transitMode != null) {
            List<String> validTransitModes = List.of("bus", "subway", "train", "tram", "rail");
            if (!validTransitModes.contains(transitMode)) {
                throw new IllegalArgumentException("Invalid transit mode. Allowed values are: Bus, Subway, Train, Tram, Rail.");
            }
        }

        String url = String.format("https://maps.googleapis.com/maps/api/directions/json?origin=%s&destination=%s&mode=%s%s&key=%s", placeOne, placeTwo, transportMode, transportMode.equalsIgnoreCase("transit") && transitMode != null ? String.format("&mode=transit&transit_mode=%s&departure_time=now", transitMode) : (transportMode.equalsIgnoreCase("transit") ? "&departure_time=now" : ""), googleMapsApiKey);

        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());


        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body());

        // System.out.println(response.body());

        if (!root.has("routes")) { // Check if "routes" key exists
            final String NO_ROUTES_FOUND_ERROR = "No routes found in the response.";
            System.err.println(NO_ROUTES_FOUND_ERROR);
            throw new IllegalArgumentException(NO_ROUTES_FOUND_ERROR);
        }
        JsonNode routes = root.get("routes");
        int numberOfRoutes = routes.size();

        if (numberOfRoutes <= 0) { // Check if there are any routes
            final String NO_LEGS_FOUND_ERROR = "No legs found in the route.";
            System.err.println(NO_LEGS_FOUND_ERROR);
            throw new IllegalArgumentException(NO_LEGS_FOUND_ERROR);
        }

        JsonNode firstRoute = routes.get(0);
        String overviewPolyline = firstRoute.path("overview_polyline").path("points").asText();
        System.out.println("Overview polyline: " + overviewPolyline);

        if (!firstRoute.has("legs")) { // Check if "legs" key exists
            final String NO_LEGS_FOUND_ERROR = "No legs found in the first route.";
            System.err.println(NO_LEGS_FOUND_ERROR);
            throw new IllegalArgumentException(NO_LEGS_FOUND_ERROR);
        }

        JsonNode legs = firstRoute.get("legs");
        System.out.println("Legs: " + legs);

        if (legs.isEmpty()) { // Check if there are any legs
            System.err.println(NO_STEPS_FOUND_ERROR);
            throw new IllegalArgumentException(NO_STEPS_FOUND_ERROR);
        }

        JsonNode firstLeg = legs.get(0);
        var firstLegDistance = firstLeg.get("distance");
        var firstLegDuration = firstLeg.get("duration");

        if (!firstLeg.has("distance") || !firstLegDistance.has("text") || !firstLeg.has("duration") || !firstLegDuration.has("text")) {
            System.err.println("Distance or duration information is missing in the first leg.");
            throw new IllegalArgumentException("Distance or duration information is missing in the first leg.");
        }

        String distance = firstLegDistance.get("text").asText();
        String duration = firstLegDuration.get("text").asText();

        List<directionsResponseDto.StepInfo> stepInfoList = new ArrayList<>();
        if (!firstLeg.has("steps")) {
            System.err.println(NO_STEPS_FOUND_ERROR);
            throw new IllegalArgumentException(NO_STEPS_FOUND_ERROR);
        }

        JsonNode steps = firstLeg.get("steps");
        int numberOfSteps = steps.size();
        System.out.println("Number of steps: " + numberOfSteps);
        for (JsonNode step : steps) {
            String stepDistance = step.get("distance").get("text").asText();
            String stepDuration = step.get("duration").get("text").asText();
            String stepInstructions = step.get("html_instructions").asText();
            String stepMode = step.get("travel_mode").asText();

            stepInfoList.add(new directionsResponseDto.StepInfo(stepMode, stepDistance, stepDuration, stepInstructions));
        }

        double emission = emissionProvider.calculateEmission(requestDTO.VehicleType(), duration, distance, transportMode);
        return new directionsResponseDto(numberOfRoutes, distance, duration, transportMode, emission, steps.size(), stepInfoList, overviewPolyline);
    }
}

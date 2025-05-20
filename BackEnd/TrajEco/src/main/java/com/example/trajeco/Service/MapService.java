package com.example.trajeco.Service;

import com.example.trajeco.dto.addressDTO;
import com.example.trajeco.dto.directionsRequestDto;
import com.example.trajeco.dto.geoCoordsResponseDTO;
import com.example.trajeco.exception.BadRequestException;
import com.example.trajeco.exception.NotFoundException;
import com.example.trajeco.util.EmissionProvider;
import com.example.trajeco.util.JwtTokenProvider;
import com.example.trajeco.dto.directionsResponseDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.github.cdimascio.dotenv.Dotenv;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class MapService {

    private final HttpClient httpClient;
    private final String googleMapsApiKey;
    
    public MapService(HttpClient httpClient) {
        this.httpClient = httpClient;
        Dotenv dotenv = Dotenv.load();
        this.googleMapsApiKey = dotenv.get("GOOGLE_MAPS_API_KEY");
    }

    @Autowired
    JwtTokenProvider jwtTokenProvider;

    @Autowired
    EmissionProvider emissionProvider;

    
    public MapService() {
        this(HttpClient.newHttpClient());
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

    public directionsResponseDto getDirection(directionsRequestDto requestDTO) {
        String placeOne = requestDTO.point1();
        String placeTwo = requestDTO.point2();
        String transportMode = requestDTO.mode();
        String transitMode = requestDTO.transitMode(); // Optional, can be null

        // Validate input parameters
        if (placeOne == null || placeOne.trim().isEmpty() || placeTwo == null || placeTwo.trim().isEmpty()) {
            throw new BadRequestException("Both origin and destination must be provided.");
        }

        placeOne = placeOne.replace(" ", "_");
        placeTwo = placeTwo.replace(" ", "_");

        // Ensure transportMode is valid
        if (!transportMode.equalsIgnoreCase("transit") &&
            !transportMode.equalsIgnoreCase("bicycling") &&
            !transportMode.equalsIgnoreCase("walking") &&
            !transportMode.equalsIgnoreCase("driving")) {
            throw new BadRequestException("Invalid transport mode. Allowed values are: Transit, Bicycling, Walking, Driving.");
        }

        // Check if transitMode is provided and valid
        if (transportMode.equalsIgnoreCase("transit") && transitMode != null) {
            List<String> validTransitModes = List.of("bus", "subway", "train", "tram", "rail");
            if (!validTransitModes.contains(transitMode.toLowerCase())) {
                throw new BadRequestException("Invalid transit mode. Allowed values are: Bus, Subway, Train, Tram, Rail.");
            }
        }

        String url = String.format(
            "https://maps.googleapis.com/maps/api/directions/json?origin=%s&destination=%s&mode=%s%s&key=%s",
            placeOne, placeTwo, transportMode,
            transportMode.equalsIgnoreCase("transit") && transitMode != null 
            ? String.format("&mode=transit&transit_mode=%s&departure_time=now", transitMode) 
            : (transportMode.equalsIgnoreCase("transit") ? "&departure_time=now" : ""),
            googleMapsApiKey
        );

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .GET()
            .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response.body());

            if (root.has("routes")) {
                JsonNode routes = root.get("routes");
                int numberOfRoutes = routes.size();

                if (numberOfRoutes > 0) {
                    JsonNode firstRoute = routes.get(0);
                    String overviewPolyline = firstRoute.path("overview_polyline").path("points").asText();
                    if (firstRoute.has("legs")) {
                        JsonNode legs = firstRoute.get("legs");
                        if (legs.size() > 0) {
                            JsonNode firstLeg = legs.get(0);
                            String distance = null;
                            String duration = null;
                            if (firstLeg.has("distance") && firstLeg.has("duration")) {
                                distance = firstLeg.get("distance").get("text").asText();
                                duration = firstLeg.get("duration").get("text").asText();
                            } else {
                                throw new BadRequestException("Distance or duration information is missing in the first leg.");
                            }

                            List<directionsResponseDto.StepInfo> stepInfoList = new ArrayList<>();
                            if (firstLeg.has("steps")) {
                                JsonNode steps = firstLeg.get("steps");
                                for (JsonNode step : steps) {
                                    String stepDistance = step.get("distance").get("text").asText();
                                    String stepDuration = step.get("duration").get("text").asText();
                                    String stepInstructions = step.get("html_instructions").asText();
                                    String stepMode = step.get("travel_mode").asText();

                                    stepInfoList.add(new directionsResponseDto.StepInfo(stepMode, stepDistance, stepDuration, stepInstructions));
                                }
                                System.out.println("Step Info List: " + requestDTO.VehicleType());
                                double Emission = emissionProvider.calculateEmission(requestDTO.VehicleType(), duration, distance, transportMode);
                                

                                return new directionsResponseDto(
                                    numberOfRoutes,
                                    distance,
                                    duration,
                                    transportMode,
                                    Emission,
                                    steps.size(),
                                    stepInfoList,
                                    overviewPolyline
                                );
                            } else {
                                throw new NotFoundException("No steps found in the first leg.");
                            }
                        } else {
                            throw new NotFoundException("No legs found in the first route.");
                        }
                    } else {
                        throw new NotFoundException("No legs found in the route.");
                    }
                } else {
                    throw new NotFoundException("No routes found in the response.");
                }
            } else {
                throw new NotFoundException("No routes found in the response.");
            }
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Error occurred while fetching directions: " + e.getMessage());
        }
    }
}
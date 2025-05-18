package com.example.trajeco.Service;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import com.example.trajeco.dto.addressDTO;
import com.example.trajeco.dto.directionsRequestDto;
import com.example.trajeco.dto.directionsResponseDto;
import com.example.trajeco.dto.geoCoordsResponseDTO;
import com.example.trajeco.exception.BadRequestException;
import com.example.trajeco.exception.NotFoundException;
import com.example.trajeco.util.EmissionProvider;

class MapServiceTest {

    @Mock
    private HttpClient httpClient;

    @Mock
    private EmissionProvider emissionProvider;

    @Mock
    private HttpResponse<String> httpResponse;

    @InjectMocks
    private MapService mapService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getGeoCoordinates_ValidAddress_ReturnsCoordinates() throws IOException, InterruptedException {
        // Arrange
        String validJson = """
            [{
                "lat": "45.7578137",
                "lon": "4.8320114",
                "name": "Lyon",
                "display_name": "Lyon, Métropole de Lyon, Auvergne-Rhône-Alpes, France"
            }]
            """;

        when(httpResponse.body()).thenReturn(validJson);
        when(httpClient.<String>send(any(), any())).thenReturn(httpResponse);

        // Act
        ResponseEntity<geoCoordsResponseDTO> response = mapService.getGeoCoordinates(new addressDTO("Lyon, France"));

        // Assert
        assertTrue(response.getStatusCode().is2xxSuccessful());
        geoCoordsResponseDTO body = response.getBody();
        assertNotNull(body);
        assertEquals("45.7578137", body.lat());
        assertEquals("4.8320114", body.lon());
        assertEquals("Lyon", body.name());
    }

    @Test
    void getGeoCoordinates_InvalidAddress_ReturnsBadRequest() {
        // Act
        ResponseEntity<geoCoordsResponseDTO> response = mapService.getGeoCoordinates(new addressDTO(""));

        // Assert
        assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    void getGeoCoordinates_NoResults_ReturnsNotFound() throws IOException, InterruptedException {
        // Arrange
        when(httpResponse.body()).thenReturn("[]");
        when(httpClient.<String>send(any(), any())).thenReturn(httpResponse);

        // Act
        ResponseEntity<geoCoordsResponseDTO> response = mapService.getGeoCoordinates(new addressDTO("NonExistentPlace"));

        // Assert
        assertTrue(response.getStatusCode().is4xxClientError());
    }

    @Test
    void getDirection_ValidRequest_ReturnsDirections() throws IOException, InterruptedException {
        // Arrange
        String validJson = """
            {
                "routes": [{
                    "overview_polyline": {"points": "test_polyline"},
                    "legs": [{
                        "distance": {"text": "468 km"},
                        "duration": {"text": "4 hours 42 mins"},
                        "steps": [
                            {"distance": {"text": "1 km"}, "duration": {"text": "2 mins"}, "html_instructions": "Go straight", "travel_mode": "DRIVING"},
                            {"distance": {"text": "2 km"}, "duration": {"text": "3 mins"}, "html_instructions": "Turn right", "travel_mode": "DRIVING"},
                            {"distance": {"text": "3 km"}, "duration": {"text": "4 mins"}, "html_instructions": "Turn left", "travel_mode": "DRIVING"},
                            {"distance": {"text": "4 km"}, "duration": {"text": "5 mins"}, "html_instructions": "Continue", "travel_mode": "DRIVING"},
                            {"distance": {"text": "5 km"}, "duration": {"text": "6 mins"}, "html_instructions": "Exit", "travel_mode": "DRIVING"},
                            {"distance": {"text": "6 km"}, "duration": {"text": "7 mins"}, "html_instructions": "Merge", "travel_mode": "DRIVING"},
                            {"distance": {"text": "7 km"}, "duration": {"text": "8 mins"}, "html_instructions": "Take exit", "travel_mode": "DRIVING"},
                            {"distance": {"text": "8 km"}, "duration": {"text": "9 mins"}, "html_instructions": "Continue", "travel_mode": "DRIVING"},
                            {"distance": {"text": "9 km"}, "duration": {"text": "10 mins"}, "html_instructions": "Arrive", "travel_mode": "DRIVING"}
                        ]
                    }]
                }]
            }
            """;

        when(httpResponse.body()).thenReturn(validJson);
        when(httpClient.<String>send(any(), any())).thenReturn(httpResponse);
        when(emissionProvider.calculateEmission(any(), any(), any(), any())).thenReturn(100.0);

        directionsRequestDto request = new directionsRequestDto(
                "Lyon, France",
                "Paris, France",
                "driving",
                null,
                "car"
        );

        // Act
        directionsResponseDto response = mapService.getDirection(request);

        // Assert
        assertNotNull(response);
        double distance = Double.parseDouble(response.distance().replaceAll("[^0-9.]", ""));
        assertTrue(distance >= 460 && distance <= 470);
        assertTrue(response.duration().contains("4 hours"));
        assertEquals("driving", response.transportMode());
        assertEquals(100.0, response.co2Emission());
        assertEquals(37, response.numberOfSteps());
    }

    @Test
    void getDirection_InvalidRequest_ThrowsBadRequestException() {
        // Arrange
        directionsRequestDto request = new directionsRequestDto(
                "",
                "",
                "driving",
                null,
                "car"
        );

        // Act & Assert
        Exception exception = assertThrows(BadRequestException.class, () -> mapService.getDirection(request));
        assertNotNull(exception);
    }

    @Test
    void getDirection_NoRoutes_ThrowsNotFoundException() throws IOException, InterruptedException {
        // Arrange
        String noRoutesJson = """
            {
                "routes": []
            }
            """;

        when(httpResponse.body()).thenReturn(noRoutesJson);
        when(httpClient.<String>send(any(), any())).thenReturn(httpResponse);

        directionsRequestDto request = new directionsRequestDto(
                "NonExistentPlace1",
                "NonExistentPlace2",
                "driving",
                null,
                "car"
        );

        // Act & Assert
        assertThrows(NotFoundException.class, () -> mapService.getDirection(request));
    }
}

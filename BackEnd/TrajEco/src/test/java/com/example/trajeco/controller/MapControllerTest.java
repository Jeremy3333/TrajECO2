package com.example.trajeco.controller;

import com.example.trajeco.dto.AddressDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MapControllerTest {

    @Mock
    private HttpClient httpClient;

    @Mock
    private HttpResponse<String> httpResponse;

    @InjectMocks
    private MapController mapController;

    @Test
    void geoCoordsWithNoBodyError400() {
        MapController mapController = new MapController();
        var response = mapController.geoCoords(null);
        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void geoCoordsWithNullAddressError400() {
        MapController mapController = new MapController();
        AddressDTO adresses = new AddressDTO(null);
        var response = mapController.geoCoords(adresses);
        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void geoCoordsWithEmptyAddressError400() {
        MapController mapController = new MapController();
        AddressDTO adresses = new AddressDTO("");
        var response = mapController.geoCoords(adresses);
        assertEquals(400, response.getStatusCode().value());
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoCoordsResponseIOExeptionError500() throws Exception {
        // Mock the response to throw an IOException
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new IOException("Network error"));

        AddressDTO adresses = new AddressDTO("1600 Amphitheatre Parkway, Mountain View, CA");
        var response = mapController.geoCoords(adresses);

        assertEquals(500, response.getStatusCode().value());
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoCoordsResponseInterruptedExceptionError500() throws Exception {
        // Mock the response to throw an InterruptedException
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new InterruptedException("Network error"));

        AddressDTO adresses = new AddressDTO("1600 Amphitheatre Parkway, Mountain View, CA");
        var response = mapController.geoCoords(adresses);

        assertEquals(500, response.getStatusCode().value());
    }

    @SuppressWarnings("unchecked")
    @ParameterizedTest
    @MethodSource("geoCoordsTestCases")
    void geoCoordsParameterizedTest(String description, String mockResponse, AddressDTO address, int expectedStatus) throws Exception {
        when(httpResponse.body()).thenReturn(mockResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(httpResponse);

        var response = mapController.geoCoords(address);

        assertEquals(expectedStatus, response.getStatusCode().value(), description);
    }

    private static Stream<Arguments> geoCoordsTestCases() {
        AddressDTO validAddress = new AddressDTO("1600 Amphitheatre Parkway, Mountain View, CA");
        AddressDTO invalidAddress = new AddressDTO("Invalid Address");

        return Stream.of(
                Arguments.of(
                        "Should return 500 when response contains invalid JSON",
                        "Invalid JSON",
                        validAddress,
                        500
                ),
                Arguments.of(
                        "Should return 404 when response is valid JSON but not in expected array format",
                        "{\"lat\":\"37.422\",\"lon\":\"-122.084\",\"name\":\"Googleplex\",\"display_name\":\"Googleplex, Amphitheatre Parkway, Mountain View, CA\"}",
                        validAddress,
                        404
                ),
                Arguments.of(
                        "Should return 404 when API returns empty response",
                        "[]",
                        invalidAddress,
                        404
                )
        );
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoCoordsWithValidAddress() throws Exception {
        // Mock the response
        String mockResponse = "[{\"lat\":\"37.422\",\"lon\":\"-122.084\",\"name\":\"Googleplex\",\"display_name\":\"Googleplex, Amphitheatre Parkway, Mountain View, CA\"}]";

        when(httpResponse.body()).thenReturn(mockResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(httpResponse);

        AddressDTO adresses = new AddressDTO("1600 Amphitheatre Parkway, Mountain View, CA");
        var response = mapController.geoCoords(adresses);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("37.422", response.getBody().lat());
        assertEquals("-122.084", response.getBody().lon());
    }
}
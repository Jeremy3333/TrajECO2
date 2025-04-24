package com.example.trajeco.controller;

import com.example.trajeco.Service.MapService;
import com.example.trajeco.dto.addressDTO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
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
    private MapService mapService;
    private MapController mapController;
    

    @BeforeEach
    public void setUp() {
        mapService = Mockito.mock(MapService.class);

        mapController = new MapController(mapService); 
    }


    @Mock
    private HttpClient httpClient;

    @Mock
    private HttpResponse<String> httpResponse;


    @Test
    void geoCoordsWithNoBodyError400() {
        MapController mapController = new MapController(mapService);
        var response = mapController.geoCoords(null);
        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void geoCoordsWithNullAddressError400() {
        MapController mapController = new MapController(mapService);
        addressDTO adresses = new addressDTO(null);
        var response = mapController.geoCoords(adresses);
        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void geoCoordsWithEmptyAddressError400() {
        MapController mapController = new MapController(mapService);
        addressDTO adresses = new addressDTO("");
        var response = mapController.geoCoords(adresses);
        assertEquals(400, response.getStatusCode().value());
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoCoordsResponseIOExeptionError500() throws Exception {
        // Mock the response to throw an IOException
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new IOException("Network error"));

        addressDTO adresses = new addressDTO("1600 Amphitheatre Parkway, Mountain View, CA");
        var response = mapController.geoCoords(adresses);

        assertEquals(500, response.getStatusCode().value());
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoCoordsResponseInterruptedExceptionError500() throws Exception {
        // Mock the response to throw an InterruptedException
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new InterruptedException("Network error"));

        addressDTO adresses = new addressDTO("1600 Amphitheatre Parkway, Mountain View, CA");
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

        addressDTO adresses = new addressDTO("1600 Amphitheatre Parkway, Mountain View, CA");
        var response = mapController.geoCoords(adresses);

        assertEquals(expectedStatus, response.getStatusCode().value(), description);
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoCoordsWithValidAddress() throws Exception {
        // Mock the response
        String mockResponse = "[{\"lat\":\"37.422\",\"lon\":\"-122.084\",\"name\":\"Googleplex\",\"display_name\":\"Googleplex, Amphitheatre Parkway, Mountain View, CA\"}]";

        when(httpResponse.body()).thenReturn(mockResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(httpResponse);

        addressDTO adresses = new addressDTO("1600 Amphitheatre Parkway, Mountain View, CA");
        var response = mapController.geoCoords(adresses);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals("37.422", response.getBody().lat());
        assertEquals("-122.084", response.getBody().lon());
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoCoordsWhenApiReturnsEmptyResponse() throws Exception {
        // Mock empty response
        String mockResponse = "[]";

        when(httpResponse.body()).thenReturn(mockResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(httpResponse);

        addressDTO adresses = new addressDTO("Invalid Address");
        var response = mapController.geoCoords(adresses);

        assertEquals(404, response.getStatusCode().value());
    }
}
package com.example.trajeco.Service;

import com.example.trajeco.dto.addressDTO;
import com.example.trajeco.dto.directionsRequestDto;
import com.example.trajeco.util.EmissionProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class MapServiceTest {

    @Mock
    private HttpClient httpClient = Mockito.mock(HttpClient.class);

    @Mock
    private EmissionProvider emissionProvider = Mockito.mock(EmissionProvider.class);

    @Mock
    private HttpResponse<String> httpResponse;

    @InjectMocks
    private MapService mapService = new MapService(emissionProvider, httpClient);

    private static Stream<Arguments> geoCoordsTestCases() {
        addressDTO validAddress = new addressDTO("1600 Amphitheatre Parkway, Mountain View, CA");
        addressDTO invalidAddress = new addressDTO("Invalid Address");

        return Stream.of(Arguments.of("Should return 500 when response contains invalid JSON", "Invalid JSON", validAddress, 500), Arguments.of("Should return 404 when response is valid JSON but not in expected array format", "{\"lat\":\"37.422\",\"lon\":\"-122.084\",\"name\":\"Googleplex\",\"display_name\":\"Googleplex, Amphitheatre Parkway, Mountain View, CA\"}", validAddress, 404), Arguments.of("Should return 404 when API returns empty response", "[]", invalidAddress, 404));
    }

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        httpResponse = Mockito.mock(HttpResponse.class);
    }

    // ------------------------------------------------------------------------
    // Test cases for geoCoords method
    @Test
    void geoCoordsWithNoBodyError400() {
        var response = mapService.getGeoCoordinates(null);
        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void geoCoordsWithNullAddressError400() {
        addressDTO adresses = new addressDTO(null);
        var response = mapService.getGeoCoordinates(adresses);
        assertEquals(400, response.getStatusCode().value());
    }

    @Test
    void geoCoordsWithEmptyAddressError400() {
        addressDTO adresses = new addressDTO("");
        var response = mapService.getGeoCoordinates(adresses);
        assertEquals(400, response.getStatusCode().value());
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoCoordsResponseIOExeptionError500() throws Exception {
        // Mock the response to throw an IOException
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenThrow(new IOException("Network error"));

        addressDTO adresses = new addressDTO("1600 Amphitheatre Parkway, Mountain View, CA");
        var response = mapService.getGeoCoordinates(adresses);

        assertEquals(500, response.getStatusCode().value());
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoCoordsResponseInterruptedExceptionError500() throws Exception {
        // Mock the response to throw an InterruptedException
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenThrow(new InterruptedException("Network error"));

        addressDTO adresses = new addressDTO("1600 Amphitheatre Parkway, Mountain View, CA");
        var response = mapService.getGeoCoordinates(adresses);

        assertEquals(500, response.getStatusCode().value());
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoCoordsMapperIOExceptionError500() throws Exception {
        // Mock the response with a valid body but invalid JSON
        String mockResponse = "Invalid JSON";

        when(httpResponse.body()).thenReturn(mockResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);

        addressDTO adresses = new addressDTO("1600 Amphitheatre Parkway, Mountain View, CA");
        var response = mapService.getGeoCoordinates(adresses);

        assertEquals(500, response.getStatusCode().value());
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoCoordsWithValidAddress() throws Exception {
        // Mock the response
        String mockResponse = "[{\"lat\":\"37.422\",\"lon\":\"-122.084\",\"name\":\"Googleplex\",\"display_name\":\"Googleplex, Amphitheatre Parkway, Mountain View, CA\"}]";

        when(httpResponse.body()).thenReturn(mockResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);

        addressDTO adresses = new addressDTO("1600 Amphitheatre Parkway, Mountain View, CA");
        var response = mapService.getGeoCoordinates(adresses);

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
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);

        addressDTO adresses = new addressDTO("Invalid Address");
        var response = mapService.getGeoCoordinates(adresses);

        assertEquals(404, response.getStatusCode().value());
    }

    @SuppressWarnings("unchecked")
    @ParameterizedTest
    @MethodSource("geoCoordsTestCases")
    void geoCoordsParameterizedTest(String description, String mockResponse, addressDTO address, int expectedStatus) throws Exception {
        when(httpResponse.body()).thenReturn(mockResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);

        var response = mapService.getGeoCoordinates(address);

        assertEquals(expectedStatus, response.getStatusCode().value(), description);
    }

    // ------------------------------------------------------------------------
    // Test cases for getDirection method

    @Test
    void getDirectionWithNullRequestThrowIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> mapService.getDirection(null));
    }

    @Test
    void getDirectionWithNullPoint1ThrowIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> mapService.getDirection(new directionsRequestDto(null, "test", "test", "test", "bus")));
    }

    @Test
    void getDirectionWithNullPoint2ThrowIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> mapService.getDirection(new directionsRequestDto("test", null, "test", "test", "bus")));
    }

    @Test
    void getDirectionWithNullModeThrowIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> mapService.getDirection(new directionsRequestDto("test", "test", null, "test", "bus")));
    }

    @Test
    void getDirectionWithInvalidModeThrowIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> mapService.getDirection(new directionsRequestDto("test", "test", "invalid", "test", "bus")));
    }

    @Test
    void getDirectionWithTransitModeButInvalidTransiteModeParameterThrowIllegalArgument() {
        assertThrows(IllegalArgumentException.class, () -> mapService.getDirection(new directionsRequestDto("test", "test", "transit", "invalid", "bus")));
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoDirectionWhenApiReturnsNoRoutesInResponseThrowIllegalArgument() throws Exception {
        // Mock empty response
        String mockResponse = "";

        when(httpResponse.body()).thenReturn(mockResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);

        directionsRequestDto test;
        test = new directionsRequestDto("test", "test", "transit", "bus", "bus");
        assertThrows(IllegalArgumentException.class, () -> mapService.getDirection(test));
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoDirectionWhenApiReturnsRoutesInResponseButEmptyArrayThrowIllegalArgument() throws Exception {
        // Mock empty response
        String mockResponse = "{\"routes\":[]}";

        when(httpResponse.body()).thenReturn(mockResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);

        directionsRequestDto test;
        test = new directionsRequestDto("test", "test", "transit", "bus", "bus");
        assertThrows(IllegalArgumentException.class, () -> mapService.getDirection(test));
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoDirectionWhenApiReturnsNoLegsResponseThrowIllegalArgument() throws Exception {
        // Mock empty response
        String mockResponse = "{" +
                "\"routes\":" +
                "[" +
                "{}" +
                "]" +
                "}";

        System.out.println(mockResponse);

        when(httpResponse.body()).thenReturn(mockResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);

        directionsRequestDto test;
        test = new directionsRequestDto("test", "test", "transit", "bus", "bus");
        assertThrows(IllegalArgumentException.class, () -> mapService.getDirection(test));
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoDirectionWhenApiReturnsLegsEmptyResponseThrowIllegalArgument() throws Exception {
        // Mock empty response
        String mockResponse = "{" +
                "\"routes\":" +
                "[" +
                "{" +
                "\"legs\":" +
                "[]" +
                "}" +
                "]" +
                "}";

        System.out.println(mockResponse);

        when(httpResponse.body()).thenReturn(mockResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);

        directionsRequestDto test;
        test = new directionsRequestDto("test", "test", "transit", "bus", "bus");
        assertThrows(IllegalArgumentException.class, () -> mapService.getDirection(test));
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoDirectionWhenApiReturnsLegsButFirstIsEmptyResponseThrowIllegalArgument() throws Exception {
        // Mock empty response
        String mockResponse = "{" +
                "\"routes\":" +
                "[" +
                "{" +
                "\"legs\":" +
                "[" +
                "{}" +
                "]" +
                "}" +
                "]" +
                "}";

        System.out.println(mockResponse);

        when(httpResponse.body()).thenReturn(mockResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);

        directionsRequestDto test;
        test = new directionsRequestDto("test", "test", "transit", "bus", "bus");
        assertThrows(IllegalArgumentException.class, () -> mapService.getDirection(test));
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoDirectionWhenApiReturnsDistanceButNoTextResponseThrowIllegalArgument() throws Exception {
        // Mock empty response
        String mockResponse = "{" +
                "\"routes\":" +
                "[" +
                "{" +
                "\"legs\":" +
                "[" +
                "{" +
                "\"distance\": {}" +
                "}" +
                "]" +
                "}" +
                "]" +
                "}";

        System.out.println(mockResponse);

        when(httpResponse.body()).thenReturn(mockResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);

        directionsRequestDto test;
        test = new directionsRequestDto("test", "test", "transit", "bus", "bus");
        assertThrows(IllegalArgumentException.class, () -> mapService.getDirection(test));
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoDirectionWhenApiReturnsDistanceButNoDurationsResponseThrowIllegalArgument() throws Exception {
        // Mock empty response
        String mockResponse = "{" +
                "\"routes\":" +
                "[" +
                "{" +
                "\"legs\":" +
                "[" +
                "{" +
                "\"distance\": " +
                "{" +
                "\"text\": \"1km\"" +
                "}" +
                "}" +
                "]" +
                "}" +
                "]" +
                "}";

        System.out.println(mockResponse);

        when(httpResponse.body()).thenReturn(mockResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);

        directionsRequestDto test;
        test = new directionsRequestDto("test", "test", "transit", "bus", "bus");
        assertThrows(IllegalArgumentException.class, () -> mapService.getDirection(test));
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoDirectionWhenApiReturnsDurationsButNoTextResponseThrowIllegalArgument() throws Exception {
        // Mock empty response
        String mockResponse = "{" +
                "\"routes\":" +
                "[" +
                "{" +
                "\"legs\":" +
                "[" +
                "{" +
                "\"distance\": " +
                "{" +
                "\"text\": \"1km\"" +
                "}," +
                "\"duration\": {}" +
                "}" +
                "]" +
                "}" +
                "]" +
                "}";

        System.out.println(mockResponse);

        when(httpResponse.body()).thenReturn(mockResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);

        directionsRequestDto test;
        test = new directionsRequestDto("test", "test", "transit", "bus", "bus");
        assertThrows(IllegalArgumentException.class, () -> mapService.getDirection(test));
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoDirectionWhenApiReturnsLegsButFirstHasNoStepsResponseThrowIllegalArgument() throws Exception {
        // Mock empty response
        String mockResponse = "{" +
                "\"routes\":" +
                "[" +
                "{" +
                "\"legs\":" +
                "[" +
                "{" +
                "\"distance\": " +
                "{" +
                "\"text\": \"1km\"" +
                "}," +
                "\"duration\":" +
                "{" +
                "\"text\": \"1 min\"" +
                "}" +
                "}" +
                "]" +
                "}" +
                "]" +
                "}";

        System.out.println(mockResponse);

        when(httpResponse.body()).thenReturn(mockResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);

        directionsRequestDto test;
        test = new directionsRequestDto("test", "test", "transit", "bus", "bus");
        assertThrows(IllegalArgumentException.class, () -> mapService.getDirection(test));
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoDirectionWhenApiReturnsEmptyStepsResponseDontThrow() throws Exception {
        // Mock empty response
        String mockResponse = "{" +
                "\"routes\":" +
                "[" +
                "{" +
                "\"legs\":" +
                "[" +
                "{" +
                "\"distance\": " +
                "{" +
                "\"text\": \"1km\"" +
                "}," +
                "\"duration\":" +
                "{" +
                "\"text\": \"1 min\"" +
                "}," +
                "\"steps\": []" +
                "}" +
                "]" +
                "}" +
                "]" +
                "}";

        System.out.println(mockResponse);

        when(httpResponse.body()).thenReturn(mockResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);

        directionsRequestDto test;
        test = new directionsRequestDto("test", "test", "transit", "bus", "bus");
        assertDoesNotThrow(() -> mapService.getDirection(test));
    }

    @SuppressWarnings("unchecked")
    @Test
    void geoDirectionWhenApiReturnsGoodResponseDontThrow() throws Exception {
        // Mock empty response
        String mockResponse = "{" +
                "\"routes\":" +
                "[" +
                "{" +
                "\"legs\":" +
                "[" +
                "{" +
                "\"distance\": " +
                "{" +
                "\"text\": \"1km\"" +
                "}," +
                "\"duration\":" +
                "{" +
                "\"text\": \"1 min\"" +
                "}," +
                "\"steps\":" +
                "[" +
                "{" +
                "\"distance\": " +
                "{" +
                "\"text\": \"1km\"" +
                "}," +
                "\"duration\":" +
                "{" +
                "\"text\": \"1 min\"" +
                "}," +
                "\"html_instructions\": \"test\"," +
                "\"travel_mode\": \"test\"" +
                "}" +
                "]" +
                "}" +
                "]" +
                "}" +
                "]" +
                "}";

        System.out.println(mockResponse);

        when(httpResponse.body()).thenReturn(mockResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);
        double emission = 32;
        when(emissionProvider.calculateEmission(any(String.class),any(String.class),any(String.class),any(String.class))).thenReturn(emission);

        directionsRequestDto test;
        test = new directionsRequestDto("test", "test", "transit", "bus", "bus");
        assertDoesNotThrow(() -> mapService.getDirection(test));
    }

    @SuppressWarnings("unchecked")
    @Test
    void getDirectionWithTransitModeAndNullTransiteModeParameter() throws Exception {
        // Mock empty response
        String mockResponse = "";

        when(httpResponse.body()).thenReturn(mockResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);

        directionsRequestDto test;
        test = new directionsRequestDto("test", "test", "transit", null, "bus");
        assertThrows(IllegalArgumentException.class, () -> mapService.getDirection(test));
    }

    @SuppressWarnings("unchecked")
    @Test
    void getDirectionWithBicyclingModeAndNullTransiteModeParameter() throws Exception {
        // Mock empty response
        String mockResponse = "";

        when(httpResponse.body()).thenReturn(mockResponse);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);

        directionsRequestDto test;
        test = new directionsRequestDto("test", "test", "bicycling", null, "bus");
        assertThrows(IllegalArgumentException.class, () -> mapService.getDirection(test));
    }
}
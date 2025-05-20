package com.example.trajeco.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;

import com.example.trajeco.dto.JournyResponseDTO;
import com.example.trajeco.entity.Journey;
import com.example.trajeco.entity.User;
import com.example.trajeco.repository.JourneyRepository;
import com.example.trajeco.util.JwtTokenProvider;

class JourneyServiceTest {

    @Mock
    private JourneyRepository journeyRepository;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private JourneyService journeyService;

    private Journey testJourney;
    private User testUser;
    private final String TEST_TOKEN = "test-token";
    private final String TEST_LOGIN = "test-user";

    @BeforeEach
    void setUp() throws Exception {
        try (var mocks = MockitoAnnotations.openMocks(this)) {
            testUser = new User();
            testUser.setLogin(TEST_LOGIN);
            
            testJourney = new Journey();
            testJourney.setId(1L);
            testJourney.setDeparturePoint("Lyon");
            testJourney.setArrivalPoint("Paris");
            testJourney.setModeOfTransport("car");
            testJourney.setTime("2024-05-18 15:00:00");
            testJourney.setCo2Emissions(120.5);
            testJourney.setUser(testUser);

            when(jwtTokenProvider.getLoginFromToken(TEST_TOKEN)).thenReturn(TEST_LOGIN);
        }
    }

    @Test
    void createJourney_ValidData_ReturnsCreatedJourney() {
        // Arrange
        when(journeyRepository.save(any(Journey.class))).thenReturn(testJourney);

        // Act
        Journey result = journeyService.createJourney(testJourney, TEST_TOKEN);

        // Assert
        assertNotNull(result);
        assertEquals(testJourney.getId(), result.getId());
        assertEquals(testJourney.getDeparturePoint(), result.getDeparturePoint());
        assertEquals(testJourney.getArrivalPoint(), result.getArrivalPoint());
        verify(journeyRepository).save(testJourney);
    }

    @Test
    void createJourney_InvalidToken_ThrowsException() {
        // Arrange
        User differentUser = new User();
        differentUser.setLogin("different-user");
        testJourney.setUser(differentUser);

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> 
            journeyService.createJourney(testJourney, TEST_TOKEN)
        );
        assertNotNull(exception);
    }

    @Test
    void getAllJourneys_ReturnsAllJourneys() {
        // Arrange
        Journey journey2 = new Journey();
        journey2.setId(2L);
        journey2.setUser(testUser);
        
        when(journeyRepository.findAll()).thenReturn(Arrays.asList(testJourney, journey2));

        // Act
        List<JournyResponseDTO> result = journeyService.getAllJourneys();

        // Assert
        assertEquals(2, result.size());
        assertEquals(testJourney.getId(), result.get(0).id());
        assertEquals(journey2.getId(), result.get(1).id());
    }

    @Test
    void getJourneysByUserLogin_ValidToken_ReturnsUserJourneys() {
        // Arrange
        when(journeyRepository.findByUserLogin(TEST_LOGIN))
            .thenReturn(Arrays.asList(testJourney));

        // Act
        List<JournyResponseDTO> result = journeyService.getJourneysByUserLogin(TEST_LOGIN, TEST_TOKEN);

        // Assert
        assertEquals(1, result.size());
        assertEquals(testJourney.getId(), result.get(0).id());
        assertEquals(testJourney.getDeparturePoint(), result.get(0).departurePoint());
    }

    @Test
    void getJourneysByUserLogin_InvalidToken_ThrowsException() {
        // Arrange
        String differentUserLogin = "different-user";

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            journeyService.getJourneysByUserLogin(differentUserLogin, TEST_TOKEN)
        );
        assertNotNull(exception);
    }

    @Test
    void getJourneyById_ValidIdAndToken_ReturnsJourney() {
        // Arrange
        when(journeyRepository.findById(1L)).thenReturn(Optional.of(testJourney));

        // Act
        JournyResponseDTO result = journeyService.getJourneyById(1L, TEST_TOKEN);

        // Assert
        assertNotNull(result);
        assertEquals(testJourney.getId(), result.id());
        assertEquals(testJourney.getDeparturePoint(), result.departurePoint());
    }

    @Test
    void getJourneyById_NotFound_ThrowsException() {
        // Arrange
        when(journeyRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            journeyService.getJourneyById(999L, TEST_TOKEN)
        );
        assertNotNull(exception);
    }

    @Test
    void updateJourney_ValidUpdate_ReturnsUpdatedJourney() {
        // Arrange
        Journey updatedJourney = new Journey();
        updatedJourney.setDeparturePoint("Marseille");
        updatedJourney.setArrivalPoint("Nice");
        updatedJourney.setModeOfTransport("train");
        updatedJourney.setTime("2024-05-19 10:00:00");
        updatedJourney.setCo2Emissions(50.0);
        updatedJourney.setUser(testUser);

        when(journeyRepository.findById(1L)).thenReturn(Optional.of(testJourney));
        when(journeyRepository.save(any(Journey.class))).thenReturn(testJourney);

        // Act
        JournyResponseDTO result = journeyService.updateJourney(1L, updatedJourney, TEST_TOKEN);

        // Assert
        assertNotNull(result);
        assertEquals(updatedJourney.getDeparturePoint(), result.departurePoint());
        assertEquals(updatedJourney.getArrivalPoint(), result.arrivalPoint());
        verify(journeyRepository).save(any(Journey.class));
    }

    @Test
    void deleteJourney_ValidIdAndToken_DeletesJourney() {
        // Arrange
        when(journeyRepository.findById(1L)).thenReturn(Optional.of(testJourney));
        when(journeyRepository.existsById(1L)).thenReturn(true);

        // Act
        journeyService.deleteJourney(1L, TEST_TOKEN);

        // Assert
        verify(journeyRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteJourney_InvalidToken_ThrowsException() {
        // Arrange
        User differentUser = new User();
        differentUser.setLogin("different-user");
        testJourney.setUser(differentUser);
        
        when(journeyRepository.findById(1L)).thenReturn(Optional.of(testJourney));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            journeyService.deleteJourney(1L, TEST_TOKEN)
        );
        assertNotNull(exception);
    }
}

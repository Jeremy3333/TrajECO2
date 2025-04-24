package com.example.trajeco.Service;

import com.example.trajeco.dto.JournyResponseDTO;
import com.example.trajeco.entity.Journey;
import com.example.trajeco.entity.User;
import com.example.trajeco.repository.JourneyRepository;
import com.example.trajeco.util.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JourneyServiceTest {

    @Mock
    private JwtTokenProvider jwtTokenProvider = new JwtTokenProvider();

    @Mock
    private JourneyRepository journeyRepository;

    @InjectMocks
    private JourneyService journeyService;

    @Test
    void createJourney_WhenLoginsMatch_SavesAndReturnsJourney() {
        // Arrange
        String token = "dummy.token.here"; // Use a dummy token that looks like JWT
        String login = "user1";
        User user = new User();
        user.setLogin(login);
        Journey journey = new Journey();
        journey.setUser(user);

        // Mock the JWT token provider to bypass actual JWT parsing
        when(jwtTokenProvider.getLoginFromToken(token)).thenReturn(login);
        when(journeyRepository.save(journey)).thenReturn(journey);

        // Act
        Journey result = journeyService.createJourney(journey, token);

        // Assert
        assertEquals(journey, result);
        verify(journeyRepository).save(journey);
    }

    @Test
    void createJourney_WhenLoginsDoNotMatch_ThrowsException() {
        // Arrange
        String token = "dummy.token.here"; // Use a dummy token that looks like JWT
        String login = "user1";
        User user = new User();
        user.setLogin("user2"); // Different login
        Journey journey = new Journey();
        journey.setUser(user);
        // Mock the JWT token provider to bypass actual JWT parsing
        when(jwtTokenProvider.getLoginFromToken(token)).thenReturn(login);
        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> journeyService.createJourney(journey, token));
        assertEquals("User login does not match the token.", exception.getMessage());
    }

    @Test
    void getAllJourneys_ReturnsAllJourneys() {
        // Arrange
        Journey journey1 = new Journey();
        journey1.setId(1L); // Set ID for the first journey
        Journey journey2 = new Journey();
        journey2.setId(2L); // Set ID for the second journey
        List<Journey> journeys = List.of(journey1, journey2);

        when(journeyRepository.findAll()).thenReturn(journeys);

        // Act
        List<JournyResponseDTO> result = journeyService.getAllJourneys();

        // Assert
        assertEquals(2, result.size());
    }

    @Test
    void getJourneysByUserLogin_WhenLoginsMatch_ReturnsJourneys() {
        // Arrange
        String token = "dummy.token.here"; // Use a dummy token that looks like JWT
        String userLogin = "user1";
        String login = "user1";
        Journey journey1 = new Journey();
        journey1.setId(1L); // Set ID for the first journey
        Journey journey2 = new Journey();
        journey2.setId(2L); // Set ID for the second journey
        List<Journey> journeys = List.of(journey1, journey2);
        // Mock the JWT token provider to bypass actual JWT parsing
        when(jwtTokenProvider.getLoginFromToken(token)).thenReturn(login);
        when(journeyRepository.findByUserLogin(userLogin)).thenReturn(journeys);
        // Act
        List<JournyResponseDTO> result = journeyService.getJourneysByUserLogin(userLogin, token);
        // Assert
        assertEquals(2, result.size());
    }

    @Test
    void getJourneysByUserLogin_WhenLoginsDoNotMatch_ThrowsException() {
        // Arrange
        String token = "dummy.token.here"; // Use a dummy token that looks like JWT
        String userLogin = "user1";
        String login = "user2"; // Different login
        // Mock the JWT token provider to bypass actual JWT parsing
        when(jwtTokenProvider.getLoginFromToken(token)).thenReturn(login);
        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> journeyService.getJourneysByUserLogin(userLogin, token));
        assertEquals("User login does not match the token.", exception.getMessage());
    }

    @Test
    void getJourneyById_WhenLoginsMatch_ReturnsJourney() {
        // Arrange
        String token = "dummy.token.here"; // Use a dummy token that looks like JWT
        String login = "user1";
        Long journeyId = 1L;
        Journey journey = new Journey();
        journey.setId(journeyId);
        journey.setUser(new User());
        journey.getUser().setLogin(login);
        // Mock the JWT token provider to bypass actual JWT parsing
        when(jwtTokenProvider.getLoginFromToken(token)).thenReturn(login);
        when(journeyRepository.findById(journeyId)).thenReturn(java.util.Optional.of(journey));
        // Act
        JournyResponseDTO result = journeyService.getJourneyById(journeyId, token);
        // Assert
        assertEquals(journeyId, result.id());
        assertEquals(login, journey.getUser().getLogin());
    }

    @Test
    void getJourneyById_WhenLoginsDoNotMatch_ThrowsException() {
        // Arrange
        String token = "dummy.token.here"; // Use a dummy token that looks like JWT
        String login = "user1";
        Long journeyId = 1L;
        Journey journey = new Journey();
        journey.setId(journeyId);
        journey.setUser(new User());
        journey.getUser().setLogin("user2"); // Different login
        // Mock the JWT token provider to bypass actual JWT parsing
        when(jwtTokenProvider.getLoginFromToken(token)).thenReturn(login);
        when(journeyRepository.findById(journeyId)).thenReturn(java.util.Optional.of(journey));
        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> journeyService.getJourneyById(journeyId, token));
        assertEquals("User login does not match the token.", exception.getMessage());
    }

    @Test
    void updateJourney_WhenLoginsMatch_UpdatesAndReturnsJourney() {
        // Arrange
        String token = "dummy.token.here";
        String login = "user1";
        Long journeyId = 1L;
        Journey existingJourney = new Journey();
        existingJourney.setId(journeyId);
        existingJourney.setUser(new User());
        existingJourney.getUser().setLogin(login);

        Journey updatedJourney = new Journey();
        updatedJourney.setId(journeyId);
        updatedJourney.setUser(new User());
        updatedJourney.getUser().setLogin(login);
        // Set updated fields here, e.g., updatedJourney.setStartPoint("New Start");

        when(jwtTokenProvider.getLoginFromToken(token)).thenReturn(login);
        when(journeyRepository.findById(journeyId)).thenReturn(java.util.Optional.of(existingJourney));
        when(journeyRepository.save(existingJourney)).thenReturn(existingJourney); // Corrected stubbing

        // Act
        JournyResponseDTO result = journeyService.updateJourney(journeyId, updatedJourney, token);

        // Assert
        assertEquals(journeyId, result.id());
        assertEquals(login, existingJourney.getUser().getLogin());
        verify(journeyRepository).save(existingJourney); // Verify the correct instance is saved
    }

    @Test
    void updateJourney_WhenLoginsDoNotMatch_ThrowsException() {
        // Arrange
        String token = "dummy.token.here"; // Use a dummy token that looks like JWT
        String login = "user1";
        Long journeyId = 1L;
        Journey existingJourney = new Journey();
        existingJourney.setId(journeyId);
        existingJourney.setUser(new User());
        existingJourney.getUser().setLogin("user2"); // Different login
        Journey updatedJourney = new Journey();
        updatedJourney.setId(journeyId);
        updatedJourney.setUser(new User());
        updatedJourney.getUser().setLogin(login); // Different login
        // Mock the JWT token provider to bypass actual JWT parsing
        when(jwtTokenProvider.getLoginFromToken(token)).thenReturn(login);
        when(journeyRepository.findById(journeyId)).thenReturn(java.util.Optional.of(existingJourney));
        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> journeyService.updateJourney(journeyId, updatedJourney, token));
        assertEquals("User login does not match the token.", exception.getMessage());
    }

    @Test
    void deleteJourney_WhenLoginsMatch_DeletesJourney() {
        // Arrange
        String token = "dummy.token.here";
        String login = "user1";
        Long journeyId = 1L;

        Journey journey = new Journey();
        journey.setId(journeyId);
        journey.setUser(new User());
        journey.getUser().setLogin(login);

        // Mock only the necessary interactions
        when(jwtTokenProvider.getLoginFromToken(token)).thenReturn(login);
        when(journeyRepository.findById(journeyId)).thenReturn(Optional.of(journey));

        // Act
        journeyService.deleteJourney(journeyId, token);

        // Assert
        verify(journeyRepository).deleteById(journeyId);
    }

    @Test
    void deleteJourney_WhenLoginsDoNotMatch_ThrowsException() {
        // Arrange
        String token = "dummy.token.here"; // Use a dummy token that looks like JWT
        String login = "user1";
        Long journeyId = 1L;
        Journey journey = new Journey();
        journey.setId(journeyId);
        journey.setUser(new User());
        journey.getUser().setLogin("user2"); // Different login
        // Mock the JWT token provider to bypass actual JWT parsing
        when(jwtTokenProvider.getLoginFromToken(token)).thenReturn(login);
        when(journeyRepository.findById(journeyId)).thenReturn(java.util.Optional.of(journey));
        // Act & Assert
        Exception exception = assertThrows(IllegalArgumentException.class, () -> journeyService.deleteJourney(journeyId, token));
        assertEquals("User login does not match the token.", exception.getMessage());
    }
}
package com.example.trajeco.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.trajeco.entity.VehicleEmission;
import com.example.trajeco.repository.VehicleEmissionRepository;

@ExtendWith(MockitoExtension.class)
class VehicleEmissionServiceTest {

    @Mock
    private VehicleEmissionRepository repository;

    @InjectMocks
    private VehicleEmissionService service;

    private VehicleEmission sampleVehicle;
    private final String USER_LOGIN = "testUser";

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        sampleVehicle = new VehicleEmission();
        sampleVehicle.setVehicleName("TestCar");
        sampleVehicle.setCo2Emission(120.0);
        sampleVehicle.setUserLogin(USER_LOGIN);
    }

    @Test
    void getAll_ReturnsAllVehicles() {
        // Arrange
        List<VehicleEmission> vehicles = Arrays.asList(
            sampleVehicle,
            new VehicleEmission("bus", "TestCar2", 150.0, "user2")
        );
        when(repository.findAll()).thenReturn(vehicles);

        // Act
        List<VehicleEmission> result = service.getAll();

        // Assert
        assertEquals(2, result.size());
        assertEquals("TestCar", result.get(0).getVehicleName());
        assertEquals("TestCar2", result.get(1).getVehicleName());
        verify(repository).findAll();
    }

    @Test
    void create_SavesNewVehicle() {
        // Arrange
        when(repository.save(any(VehicleEmission.class))).thenReturn(sampleVehicle);

        // Act
        VehicleEmission result = service.create(sampleVehicle);

        // Assert
        assertNotNull(result);
        assertEquals(sampleVehicle.getVehicleName(), result.getVehicleName());
        assertEquals(sampleVehicle.getCo2Emission(), result.getCo2Emission());
        verify(repository).save(sampleVehicle);
    }

    @Test
    void update_ExistingVehicle_UpdatesSuccessfully() {
        // Arrange
        VehicleEmission updatedVehicle = new VehicleEmission();
        updatedVehicle.setVehicleName("TestCar");
        updatedVehicle.setCo2Emission(130.0);
        updatedVehicle.setUserLogin(USER_LOGIN);

        when(repository.findById("TestCar")).thenReturn(Optional.of(sampleVehicle));
        when(repository.save(any(VehicleEmission.class))).thenReturn(updatedVehicle);

        // Act
        VehicleEmission result = service.update("TestCar", updatedVehicle, USER_LOGIN);

        // Assert
        assertNotNull(result);
        assertEquals(130.0, result.getCo2Emission());
        verify(repository).save(any(VehicleEmission.class));
    }

    @Test
    void update_NonExistentVehicle_ThrowsException() {
        // Arrange
        when(repository.findById("NonExistent")).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> 
            service.update("NonExistent", sampleVehicle, USER_LOGIN)
        );
        assertNotNull(exception);
    }

    @Test
    void update_UnauthorizedUser_ThrowsException() {
        // Arrange
        when(repository.findById("TestCar")).thenReturn(Optional.of(sampleVehicle));

        // Act & Assert
        SecurityException exception = assertThrows(SecurityException.class, () -> 
            service.update("TestCar", sampleVehicle, "differentUser")
        );
        assertNotNull(exception);
    }

    @Test
    void delete_ExistingVehicle_DeletesSuccessfully() {
        // Arrange
        when(repository.findById("TestCar")).thenReturn(Optional.of(sampleVehicle));

        // Act
        service.delete("TestCar", USER_LOGIN);

        // Assert
        verify(repository).delete(sampleVehicle);
    }

    @Test
    void delete_NonExistentVehicle_ThrowsException() {
        // Arrange
        when(repository.findById("NonExistent")).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> 
            service.delete("NonExistent", USER_LOGIN)
        );
        assertNotNull(exception);
    }

    @Test
    void delete_UnauthorizedUser_ThrowsException() {
        // Arrange
        when(repository.findById("TestCar")).thenReturn(Optional.of(sampleVehicle));

        // Act & Assert
        SecurityException exception = assertThrows(SecurityException.class, () ->
            service.delete("TestCar", "differentUser")
        );
        assertNotNull(exception);
    }
}

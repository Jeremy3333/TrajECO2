package com.example.trajeco.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.trajeco.entity.VehicleEmission;
import com.example.trajeco.exception.NotFoundException;
import com.example.trajeco.repository.VehicleEmissionRepository;

@ExtendWith(MockitoExtension.class)
public class EmissionProviderTest {

    @Mock
    private VehicleEmissionRepository vehicleEmissionRepository;

    @InjectMocks
    private EmissionProvider emissionProvider;

    private VehicleEmission testEmission;

    @BeforeEach
    void setUp() {
        testEmission = new VehicleEmission();
        testEmission.setVehicleName("car");
        testEmission.setCo2Emission(120);
    }

    @Test
    void testCalculateEmission_Walking() {
        double result = emissionProvider.calculateEmission(null, "1 hour", "10 km", "walking");
        assertEquals(0.0, result);
    }

    @Test
    void testCalculateEmission_EBicycling() {
        double result = emissionProvider.calculateEmission("Ebicycling", "1 hour", "10 km", "bicycling");
        assertEquals(0.0, result);
    }

    @Test
    void testCalculateEmission_WithVehicleType() throws NotFoundException {
        when(vehicleEmissionRepository.findById(anyString()))
            .thenReturn(java.util.Optional.of(testEmission));

        double result = emissionProvider.calculateEmission("car", "1 hour", "10 km", "car");
        assertTrue(result > 0);
    }

    @Test
    void testCalculateEmission_WithMiles() throws NotFoundException {
        when(vehicleEmissionRepository.findById(anyString()))
            .thenReturn(java.util.Optional.of(testEmission));

        double result = emissionProvider.calculateEmission("car", "1 hour", "10 mi", "car");
        assertTrue(result > 0);
    }

    @Test
    void testCalculateEmission_ThrowsNotFoundException() {
        when(vehicleEmissionRepository.findById(anyString()))
            .thenReturn(java.util.Optional.empty());

        assertThrows(NotFoundException.class, () -> 
            emissionProvider.calculateEmission("nonexistent", "1 hour", "10 km", "car"));
    }

    @Test
    void testParseTimeToHours() {
        double hours = emissionProvider.parseTimeToHours("1 day 2 hours 30 min");
        assertEquals(26.5, hours);
    }

    @Test
    void testGetSpeedFactor() {
        assertEquals(1.3, emissionProvider.getSpeedFactor(20));
        assertEquals(1.1, emissionProvider.getSpeedFactor(40));
        assertEquals(1.0, emissionProvider.getSpeedFactor(70));
        assertEquals(1.2, emissionProvider.getSpeedFactor(90));
        assertEquals(1.4, emissionProvider.getSpeedFactor(120));
        assertEquals(1.6, emissionProvider.getSpeedFactor(150));
    }
}

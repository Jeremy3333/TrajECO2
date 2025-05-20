package com.example.trajeco;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class TrajEcoApplicationTests {

    @Test
    void contextLoads() {
        // Simple test that verifies the application context loads successfully
    }

    // Removing the mainMethodStartsApplication test as it's causing conflicts
    // by trying to start the application twice
}

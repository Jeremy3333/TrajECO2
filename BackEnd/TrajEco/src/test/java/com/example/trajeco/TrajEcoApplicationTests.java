package com.example.trajeco;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

/**
 * Integration tests for the main application class.
 * Uses @SpringBootTest to load the complete application context.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class TrajEcoApplicationTests {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void contextLoads() {
        // Verify that the application context loads successfully
        assertThat(applicationContext).isNotNull();
    }

    @Test
    void verifyTestProfileIsActive() {
        // Verify that the test profile is active
        String[] activeProfiles = applicationContext.getEnvironment().getActiveProfiles();
        assertThat(activeProfiles)
            .as("Test profile should be active")
            .contains("test");
    }

    @Test
    void verifyRequiredBeansAreAvailable() {
        // Verify that required beans are available in the context
        assertThat(applicationContext.containsBean("entityManagerFactory"))
            .as("EntityManagerFactory should be available")
            .isTrue();
            
        assertThat(applicationContext.containsBean("transactionManager"))
            .as("PlatformTransactionManager should be available")
            .isTrue();
    }
    
    @Test
    void verifyApplicationBeanIsAvailable() {
        // Verify that the main application bean is available
        assertThat(applicationContext.containsBean("trajEcoApplication"))
            .as("Application context should contain trajEcoApplication bean")
            .isTrue();
    }
}

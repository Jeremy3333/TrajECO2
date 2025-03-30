package com.example.trajeco;

import org.junit.jupiter.api.Test;
import org.springframework.boot.builder.SpringApplicationBuilder;

import static org.junit.jupiter.api.Assertions.*;

class ServletInitializerTest {

    @Test
    void configure() {
        ServletInitializer servletInitializer = new ServletInitializer();
        assertNotNull(servletInitializer.configure(new SpringApplicationBuilder()));
    }
}
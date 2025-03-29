package com.example.trajeco.Controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HelloWorldTest {

    @Test
    void helloWorld() {
        HelloWorld helloWorld = new HelloWorld();
        assertEquals("Hello, World! yeah", helloWorld.helloWorld());
    }
}
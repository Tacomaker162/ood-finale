package com.mckl.roastcraft;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the RoastCraft Online Coffee Bean Store & Management System.
 * <p>
 * {@code @SpringBootApplication} enables auto-configuration, component scanning across
 * {@code com.mckl.roastcraft.*}, and Spring Boot startup with embedded Tomcat + H2/MySQL.
 */
@SpringBootApplication
public class RoastCraftApplication {

    /** Launches the embedded Spring Boot web server. */
    public static void main(String[] args) {
        SpringApplication.run(RoastCraftApplication.class, args);
    }
}

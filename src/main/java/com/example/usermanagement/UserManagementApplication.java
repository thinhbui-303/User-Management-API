package com.example.usermanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main application class for the User Management API.
 */
@SpringBootApplication
public class UserManagementApplication {

    /**
     * Application entry point.
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(UserManagementApplication.class, args);
    }

}

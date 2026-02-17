package com.Bruis3r.banking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * This will be the main entry point of the application
 */
@SpringBootApplication
@EnableAsync
public class BankingApplication {

    public static void main(String[] args) {
        // SpringApplication is a class that knows how to boot a class
        // run method would simply run the application
        // BankingApplication.class is the class so it knows whats the entry point
        // cli arguments
        SpringApplication.run(BankingApplication.class, args);
    }
}

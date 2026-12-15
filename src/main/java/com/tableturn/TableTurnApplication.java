package com.tableturn;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Entry point of the TableTurn app. Starts Spring Boot and scans for
 * settings records such as {@link com.tableturn.config.TableTurnSettings}.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class TableTurnApplication {

    public static void main(String[] args) {
        SpringApplication.run(TableTurnApplication.class, args);
    }
}
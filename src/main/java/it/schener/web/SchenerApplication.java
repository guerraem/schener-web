package it.schener.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties({SessionProperties.class, PrivacyProperties.class})
public class SchenerApplication {

    public static void main(String[] args) {
        SpringApplication.run(SchenerApplication.class, args);
    }
}

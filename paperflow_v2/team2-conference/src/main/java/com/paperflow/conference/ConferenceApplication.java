package com.paperflow.conference;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.paperflow")
@EntityScan(basePackages = "com.paperflow")
@EnableJpaRepositories(basePackages = "com.paperflow")
public class ConferenceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ConferenceApplication.class, args);
    }
}

package com.paperflow.identity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.paperflow")
@EntityScan(basePackages = {"com.paperflow.cms.domain", "com.paperflow.identity.domain"})
@EnableJpaRepositories(basePackages = {"com.paperflow.cms.repository", "com.paperflow.identity.repository"})
public class IdentityApplication {
    public static void main(String[] args) {
        SpringApplication.run(IdentityApplication.class, args);
    }
}

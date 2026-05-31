package com.healthcare.patient;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.healthcare.patient", "com.healthcare.common", "com.healthcare.security", "com.healthcare.config"})
@EnableFeignClients(basePackages = "com.healthcare.client")
@EntityScan(basePackages = "com.healthcare.patient")
@EnableJpaRepositories(basePackages = "com.healthcare.patient")
public class PatientServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PatientServiceApplication.class, args);
    }
}


package com.healthcare.appointment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.healthcare.appointment", "com.healthcare.common", "com.healthcare.security", "com.healthcare.config"})
@EnableFeignClients(basePackages = "com.healthcare.client")
@EntityScan(basePackages = {
        "com.healthcare.appointment",
        "com.healthcare.doctor",
        "com.healthcare.patient.entity"
})
@EnableJpaRepositories(basePackages = {
        "com.healthcare.appointment",
        "com.healthcare.doctor",
        "com.healthcare.patient.repository"
})
public class AppointmentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AppointmentServiceApplication.class, args);
    }
}


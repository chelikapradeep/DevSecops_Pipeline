package com.healthcare.patient;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "debug=false",
        "spring.main.allow-bean-definition-overriding=true",
        "spring.security.user.password=unused",
        "spring.security.user.name=unused",
        "spring.datasource.url=jdbc:h2:mem:healthcare-test;DB_CLOSE_DELAY=-1;MODE=MySQL",

        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.demo-data.enabled=false"
})
class PatientServiceApplicationTests {

    @Test
    void contextLoads() {
    }
}

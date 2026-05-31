package com.healthcare;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.healthcare.client.PatientClient;
import com.healthcare.common.enums.Role;
import com.healthcare.patient.dto.UserProfileResponse;
import com.healthcare.patient.entity.AppUser;
import com.healthcare.patient.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.when;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "debug=false",
        "spring.datasource.url=jdbc:h2:mem:healthcare-test;DB_CLOSE_DELAY=-1;MODE=MySQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.demo-data.enabled=false"
})
@AutoConfigureMockMvc
class HealthcarePlatformApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @MockBean
    private PatientClient patientClient;

    @Test
    void registerLoginAndBookAppointment() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        JsonNode doctor = register("Dr Demo", "doctor-" + suffix + "@example.com", "DOCTOR");
        JsonNode patient = register("Patient Demo", "patient-" + suffix + "@example.com", "PATIENT");

        String patientToken = patient.get("token").asText();
        assertThat(patientToken).isNotBlank();
        assertThat(patientToken.split("\\.")).hasSize(3);

        AppUser savedPatient = userRepository.findByEmail(patient.get("email").asText()).orElseThrow();
        assertThat(savedPatient.getPasswordHash()).isNotEqualTo("password123");
        assertThat(savedPatient.getPasswordHash()).startsWith("$2");

        mockMvc.perform(get("/profile/{id}", patient.get("userId").asLong())
                        .header("Authorization", "Bearer " + patientToken))
                .andExpect(status().isOk());

        when(patientClient.getByEmail(patient.get("email").asText()))
                .thenReturn(userProfile(patient, Role.PATIENT));
        when(patientClient.getById(patient.get("userId").asLong()))
                .thenReturn(userProfile(patient, Role.PATIENT));
        when(patientClient.getById(doctor.get("userId").asLong()))
                .thenReturn(userProfile(doctor, Role.DOCTOR));

        LocalDateTime appointment = LocalDateTime.now().plusDays(2).withSecond(0).withNano(0);
        Map<String, Object> appointmentRequest = Map.of(
                "patientId", patient.get("userId").asLong(),
                "doctorId", doctor.get("userId").asLong(),
                "appointmentDate", appointment.toLocalDate(),
                "time", appointment.toLocalTime(),
                "reason", "Smoke test consultation"
        );

        mockMvc.perform(post("/appointments")
                        .header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(appointmentRequest)))
                .andExpect(status().isOk());
    }

    private UserProfileResponse userProfile(JsonNode user, Role role) {
        return new UserProfileResponse(
                user.get("userId").asLong(),
                user.get("fullName").asText(),
                user.get("email").asText(),
                role,
                Instant.now()
        );
    }

    private JsonNode register(String fullName, String email, String role) throws Exception {
        Map<String, String> request = Map.of(
                "fullName", fullName,
                "email", email,
                "password", "password123",
                "role", role
        );
        String response = mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return objectMapper.readTree(response);
    }
}

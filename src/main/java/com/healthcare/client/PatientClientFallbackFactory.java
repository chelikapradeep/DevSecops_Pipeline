package com.healthcare.client;

import com.healthcare.patient.dto.UserProfileResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PatientClientFallbackFactory implements FallbackFactory<PatientClient> {

    private static final Logger log = LoggerFactory.getLogger(PatientClientFallbackFactory.class);

    @Override
    public PatientClient create(Throwable cause) {
        log.warn("PatientClient fallback activated: {}", cause.getMessage(), cause);
        return new PatientClient() {
            @Override
            public UserProfileResponse getById(Long id) {
                log.debug("PatientClient fallback getById({})", id);
                // Avoid nulls for callers that don’t always defensively handle fallback results.
                return new UserProfileResponse(id, "", "", null, java.time.Instant.EPOCH);
            }

            @Override
            public UserProfileResponse getByEmail(String email) {
                log.debug("PatientClient fallback getByEmail({})", email);
                return new UserProfileResponse(null, "", email, null, java.time.Instant.EPOCH);
            }
        };
    }
}

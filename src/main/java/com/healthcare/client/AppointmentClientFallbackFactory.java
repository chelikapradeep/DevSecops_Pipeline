package com.healthcare.client;

import com.healthcare.client.dto.AppointmentInfoDto;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class AppointmentClientFallbackFactory implements FallbackFactory<AppointmentClient> {

    private static final Logger log = LoggerFactory.getLogger(AppointmentClientFallbackFactory.class);

    @Override
    public AppointmentClient create(Throwable cause) {
        log.warn("AppointmentClient fallback activated: {}", cause.getMessage(), cause);
        return new AppointmentClient() {
            @Override
            public List<AppointmentInfoDto> findByPatientId(Long patientId) {
                log.debug("AppointmentClient fallback findByPatientId({})", patientId);
                return Collections.emptyList();
            }

            @Override
            public AppointmentInfoDto findById(Long appointmentId) {
                log.debug("AppointmentClient fallback findById({})", appointmentId);
                // Avoid nulls for callers that don’t always defensively handle fallback results.
                return new AppointmentInfoDto(
                        appointmentId,
                        null,
                        null,
                        "",
                        "",
                        null,
                        null,
                        null
                );
            }
        };
    }
}

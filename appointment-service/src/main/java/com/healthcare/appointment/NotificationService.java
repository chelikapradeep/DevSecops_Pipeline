package com.healthcare.appointment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    public void appointmentBooked(Appointment appointment) {
        log.info("Notification sent: appointment {} booked for patient {} with doctor {} at {}",
                appointment.getId(),
                appointment.getPatient().getEmail(),
                appointment.getDoctor().getEmail(),
                appointment.getAppointmentTime());
    }
}

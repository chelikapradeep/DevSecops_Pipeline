package com.healthcare.common;

import com.healthcare.appointment.Appointment;
import com.healthcare.appointment.AppointmentRepository;
import com.healthcare.doctor.Doctor;
import com.healthcare.doctor.DoctorRepository;
import com.healthcare.common.enums.Role;
import com.healthcare.patient.entity.AppUser;
import com.healthcare.patient.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@ConditionalOnProperty(prefix = "app.demo-data", name = "enabled", havingValue = "true")
public class DemoDataLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataLoader.class);
    private static final String DEMO_PASSWORD = "password123";

    private final UserRepository userRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataLoader(
            UserRepository userRepository,
            AppointmentRepository appointmentRepository,
            DoctorRepository doctorRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.existsByEmail("patient@example.com")) {
            log.info("Demo data already exists");
            return;
        }

        AppUser patient = createUser("Priya Sharma", "patient@example.com", Role.PATIENT);
        AppUser doctor = createUser("Dr Arjun Mehta", "doctor@example.com", Role.DOCTOR);
        createUser("Admin User", "admin@example.com", Role.ADMIN);

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentTime(LocalDateTime.now().plusDays(2).withSecond(0).withNano(0));
        appointment.setReason("Follow-up consultation");
        appointmentRepository.save(appointment);

        // seed doctor table entries (for /doctors endpoint)
        if (doctorRepository.count() == 0) {
            Doctor d1 = new Doctor();
            d1.setDoctorName("Dr Arjun Mehta");
            d1.setSpecialization("Cardiology");
            d1.setExperience(12);
            d1.setAvailability("Mon-Fri 09:00-13:00");
            doctorRepository.save(d1);

            Doctor d2 = new Doctor();
            d2.setDoctorName("Dr Nisha Kapoor");
            d2.setSpecialization("Dermatology");
            d2.setExperience(8);
            d2.setAvailability("Tue,Thu 14:00-18:00");
            doctorRepository.save(d2);
        }

        log.info("Demo data loaded. Login with patient@example.com, doctor@example.com, or admin@example.com using password '{}'", DEMO_PASSWORD);
    }

    private AppUser createUser(String fullName, String email, Role role) {
        AppUser user = new AppUser();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(DEMO_PASSWORD));
        user.setRole(role);
        return userRepository.save(user);
    }
}

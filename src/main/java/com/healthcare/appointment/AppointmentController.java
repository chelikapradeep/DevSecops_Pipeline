package com.healthcare.appointment;

import com.healthcare.appointment.dto.AppointmentResponse;
import com.healthcare.appointment.dto.BookAppointmentRequest;
import com.healthcare.appointment.dto.CancelAppointmentRequest;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping("/book")
    AppointmentResponse book(@Valid @RequestBody BookAppointmentRequest request, Authentication authentication) {
        return appointmentService.book(authentication.getName(), request);
    }

    @GetMapping("/history")
    List<AppointmentResponse> history(Authentication authentication) {
        return appointmentService.history(authentication.getName());
    }

    @PostMapping("/cancel")
    AppointmentResponse cancel(@Valid @RequestBody CancelAppointmentRequest request, Authentication authentication) {
        return appointmentService.cancel(authentication.getName(), request.appointmentId());
    }
}

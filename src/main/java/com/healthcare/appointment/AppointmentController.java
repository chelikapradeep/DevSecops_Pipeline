package com.healthcare.appointment;

import com.healthcare.appointment.dto.AppointmentResponse;
import com.healthcare.appointment.dto.BookAppointmentRequest;
import com.healthcare.appointment.dto.CancelAppointmentRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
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
@Tag(name = "Appointments", description = "APIs to book, list and cancel appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

        @Operation(summary = "Book appointment",
            responses = {
                @ApiResponse(responseCode = "200", description = "Appointment booked",
                    content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = AppointmentResponse.class))),
                @ApiResponse(responseCode = "400", description = "Bad request", content = @Content),
                @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
            }
        )
        @PostMapping("/book")
        AppointmentResponse book(@Valid @RequestBody BookAppointmentRequest request, Authentication authentication) {
        return appointmentService.book(authentication.getName(), request);
        }

        @Operation(summary = "Get appointment history for current user",
            responses = {
                @ApiResponse(responseCode = "200", description = "List of appointments",
                    content = @Content(mediaType = "application/json",
                        schema = @Schema(implementation = AppointmentResponse.class))),
                @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
            }
        )
        @GetMapping("/history")
        List<AppointmentResponse> history(Authentication authentication) {
        return appointmentService.history(authentication.getName());
        }

    @Operation(summary = "Cancel an appointment",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Appointment cancelled",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = AppointmentResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Bad request", content = @Content),
                    @ApiResponse(responseCode = "403", description = "Forbidden", content = @Content)
            }
    )
    @PostMapping("/cancel")
    AppointmentResponse cancel(@Valid @RequestBody CancelAppointmentRequest request, Authentication authentication) {
        return appointmentService.cancel(authentication.getName(), request.appointmentId());
    }
}

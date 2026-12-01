package pl.beautysalon.appointment;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

public record AppointmentRequest(
        @NotNull Long clientId,
        @NotNull Long employeeId,
        @NotNull Long treatmentId,
        @NotNull @Future LocalDateTime startTime) {
}

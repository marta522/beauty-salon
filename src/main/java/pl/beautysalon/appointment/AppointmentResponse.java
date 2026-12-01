package pl.beautysalon.appointment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AppointmentResponse(
        Long id,
        Long clientId,
        String clientName,
        Long employeeId,
        String employeeName,
        Long treatmentId,
        String treatmentName,
        LocalDateTime startTime,
        LocalDateTime endTime,
        BigDecimal finalPrice,
        AppointmentStatus status) {

    public static AppointmentResponse from(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getClient().getId(),
                appointment.getClient().fullName(),
                appointment.getEmployee().getId(),
                appointment.getEmployee().fullName(),
                appointment.getTreatment().getId(),
                appointment.getTreatment().getName(),
                appointment.getStartTime(),
                appointment.getEndTime(),
                appointment.getFinalPrice(),
                appointment.getStatus());
    }
}

package pl.beautysalon.treatment;

import java.math.BigDecimal;

public record TreatmentResponse(
        Long id,
        String name,
        String description,
        int durationMinutes,
        BigDecimal price) {

    public static TreatmentResponse from(Treatment treatment) {
        return new TreatmentResponse(
                treatment.getId(),
                treatment.getName(),
                treatment.getDescription(),
                treatment.getDurationMinutes(),
                treatment.getPrice());
    }
}

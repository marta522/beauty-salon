package pl.beautysalon.employee;

import java.util.Set;
import java.util.stream.Collectors;

import pl.beautysalon.treatment.Treatment;

public record EmployeeResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        Set<Long> treatmentIds) {

    public static EmployeeResponse from(Employee employee) {
        Set<Long> treatmentIds = employee.getTreatments().stream()
                .map(Treatment::getId)
                .collect(Collectors.toSet());
        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                treatmentIds);
    }
}

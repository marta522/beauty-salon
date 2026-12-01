package pl.beautysalon.appointment;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pl.beautysalon.appointment.pricing.ClientHistory;
import pl.beautysalon.appointment.pricing.PriceCalculator;
import pl.beautysalon.client.Client;
import pl.beautysalon.client.ClientService;
import pl.beautysalon.common.BusinessRuleException;
import pl.beautysalon.common.ResourceNotFoundException;
import pl.beautysalon.employee.Employee;
import pl.beautysalon.employee.EmployeeService;
import pl.beautysalon.treatment.Treatment;
import pl.beautysalon.treatment.TreatmentService;

@Service
@RequiredArgsConstructor
@Transactional
public class DefaultAppointmentService implements AppointmentService {

    private static final String RESOURCE_NAME = "Appointment";

    private final AppointmentRepository appointmentRepository;
    private final ClientService clientService;
    private final EmployeeService employeeService;
    private final TreatmentService treatmentService;
    private final PriceCalculator priceCalculator;

    @Override
    public AppointmentResponse book(AppointmentRequest request) {
        Client client = clientService.getEntity(request.clientId());
        Employee employee = employeeService.getEntity(request.employeeId());
        Treatment treatment = treatmentService.getEntity(request.treatmentId());

        ensureEmployeePerformsTreatment(employee, treatment);

        LocalDateTime startTime = request.startTime();
        LocalDateTime endTime = startTime.plusMinutes(treatment.getDurationMinutes());
        ensureTimeSlotIsFree(employee, startTime, endTime);

        BigDecimal finalPrice = priceCalculator.calculate(treatment.getPrice(), historyOf(client));
        Appointment appointment = new Appointment(client, employee, treatment, startTime, endTime, finalPrice);
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    @Override
    @Transactional(readOnly = true)
    public AppointmentResponse getById(Long id) {
        return AppointmentResponse.from(getEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppointmentResponse> findByClient(Long clientId) {
        Client client = clientService.getEntity(clientId);
        return appointmentRepository.findByClientIdOrderByStartTimeDesc(client.getId()).stream()
                .map(AppointmentResponse::from)
                .toList();
    }

    @Override
    public AppointmentResponse cancel(Long id) {
        return changeStatus(id, AppointmentStatus.CANCELLED);
    }

    @Override
    public AppointmentResponse complete(Long id) {
        return changeStatus(id, AppointmentStatus.COMPLETED);
    }

    private AppointmentResponse changeStatus(Long id, AppointmentStatus newStatus) {
        Appointment appointment = getEntity(id);
        if (appointment.getStatus() != AppointmentStatus.SCHEDULED) {
            throw new BusinessRuleException("Only scheduled appointments can be changed; current status: "
                    + appointment.getStatus());
        }
        appointment.setStatus(newStatus);
        return AppointmentResponse.from(appointmentRepository.save(appointment));
    }

    private Appointment getEntity(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, id));
    }

    private void ensureEmployeePerformsTreatment(Employee employee, Treatment treatment) {
        if (!employee.canPerform(treatment)) {
            throw new BusinessRuleException(employee.fullName() + " does not perform treatment '"
                    + treatment.getName() + "'");
        }
    }

    private void ensureTimeSlotIsFree(Employee employee, LocalDateTime start, LocalDateTime end) {
        if (appointmentRepository.existsOverlapping(employee.getId(), start, end, AppointmentStatus.SCHEDULED)) {
            throw new BusinessRuleException(employee.fullName() + " is already booked between "
                    + start + " and " + end);
        }
    }

    private ClientHistory historyOf(Client client) {
        long scheduled = appointmentRepository.countByClientIdAndStatus(client.getId(), AppointmentStatus.SCHEDULED);
        long completed = appointmentRepository.countByClientIdAndStatus(client.getId(), AppointmentStatus.COMPLETED);
        return new ClientHistory(scheduled, completed);
    }
}

package pl.beautysalon.appointment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pl.beautysalon.appointment.pricing.ClientHistory;
import pl.beautysalon.appointment.pricing.PriceCalculator;
import pl.beautysalon.client.Client;
import pl.beautysalon.client.ClientService;
import pl.beautysalon.common.BusinessRuleException;
import pl.beautysalon.employee.Employee;
import pl.beautysalon.employee.EmployeeService;
import pl.beautysalon.treatment.Treatment;
import pl.beautysalon.treatment.TreatmentService;

@ExtendWith(MockitoExtension.class)
class DefaultAppointmentServiceTest {

    private static final LocalDateTime START = LocalDateTime.of(2030, 5, 10, 10, 0);

    @Mock
    private AppointmentRepository appointmentRepository;
    @Mock
    private ClientService clientService;
    @Mock
    private EmployeeService employeeService;
    @Mock
    private TreatmentService treatmentService;
    @Mock
    private PriceCalculator priceCalculator;

    @InjectMocks
    private DefaultAppointmentService appointmentService;

    private Client client;
    private Employee employee;
    private Treatment treatment;

    @BeforeEach
    void setUp() {
        client = new Client();
        client.setId(1L);
        client.setFirstName("Anna");
        client.setLastName("Kowalska");

        treatment = new Treatment("Manicure", null, 60, new BigDecimal("100.00"));
        treatment.setId(3L);

        employee = new Employee();
        employee.setId(2L);
        employee.setFirstName("Ewa");
        employee.setLastName("Nowak");
        employee.setTreatments(Set.of(treatment));
    }

    private AppointmentRequest request() {
        return new AppointmentRequest(1L, 2L, 3L, START);
    }

    private void stubEntityLookups() {
        when(clientService.getEntity(1L)).thenReturn(client);
        when(employeeService.getEntity(2L)).thenReturn(employee);
        when(treatmentService.getEntity(3L)).thenReturn(treatment);
    }

    @Test
    @DisplayName("book saves a scheduled appointment with end time and discounted price")
    void book_whenSlotIsFree_savesAppointmentWithCalculatedPrice() {
        stubEntityLookups();
        when(appointmentRepository.existsOverlapping(eq(2L), eq(START), eq(START.plusMinutes(60)),
                eq(AppointmentStatus.SCHEDULED))).thenReturn(false);
        when(priceCalculator.calculate(eq(new BigDecimal("100.00")), any(ClientHistory.class)))
                .thenReturn(new BigDecimal("90.00"));
        when(appointmentRepository.save(any(Appointment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AppointmentResponse response = appointmentService.book(request());

        assertEquals(START, response.startTime());
        assertEquals(START.plusMinutes(60), response.endTime());
        assertEquals(new BigDecimal("90.00"), response.finalPrice());
        assertEquals(AppointmentStatus.SCHEDULED, response.status());
    }

    @Test
    @DisplayName("book rejects a time slot that overlaps another appointment of the employee")
    void book_whenTimeSlotOverlaps_throwsBusinessRuleException() {
        stubEntityLookups();
        when(appointmentRepository.existsOverlapping(eq(2L), any(), any(), eq(AppointmentStatus.SCHEDULED)))
                .thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> appointmentService.book(request()));

        verify(appointmentRepository, never()).save(any());
    }

    @Test
    @DisplayName("book rejects an employee who does not perform the treatment")
    void book_whenEmployeeCannotPerformTreatment_throwsBusinessRuleException() {
        employee.setTreatments(Set.of());
        stubEntityLookups();

        assertThrows(BusinessRuleException.class, () -> appointmentService.book(request()));

        verify(appointmentRepository, never()).save(any());
    }

    @Test
    @DisplayName("cancel changes a scheduled appointment to cancelled")
    void cancel_whenScheduled_setsStatusCancelled() {
        Appointment appointment = new Appointment(client, employee, treatment, START, START.plusMinutes(60),
                new BigDecimal("100.00"));
        when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));
        when(appointmentRepository.save(any(Appointment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AppointmentResponse response = appointmentService.cancel(10L);

        assertEquals(AppointmentStatus.CANCELLED, response.status());
    }

    @Test
    @DisplayName("a completed appointment cannot be cancelled")
    void cancel_whenAlreadyCompleted_throwsBusinessRuleException() {
        Appointment appointment = new Appointment(client, employee, treatment, START, START.plusMinutes(60),
                new BigDecimal("100.00"));
        appointment.setStatus(AppointmentStatus.COMPLETED);
        when(appointmentRepository.findById(10L)).thenReturn(Optional.of(appointment));

        assertThrows(BusinessRuleException.class, () -> appointmentService.cancel(10L));

        verify(appointmentRepository, never()).save(any());
    }
}

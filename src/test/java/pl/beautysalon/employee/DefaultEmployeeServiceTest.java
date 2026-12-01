package pl.beautysalon.employee;

import java.math.BigDecimal;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.beautysalon.common.BusinessRuleException;
import pl.beautysalon.treatment.Treatment;
import pl.beautysalon.treatment.TreatmentService;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DefaultEmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private TreatmentService treatmentService;

    @InjectMocks
    private DefaultEmployeeService employeeService;

    @Test
    void shouldCreateEmployeeWithAssignedTreatments() {
        Treatment manicure = new Treatment();
        manicure.setId(1L);
        manicure.setName("Manicure");
        manicure.setDurationMinutes(60);
        manicure.setPrice(new BigDecimal("120.00"));

        EmployeeRequest request = new EmployeeRequest("Ewa", "Nowak", "ewa@salon.pl", Set.of(1L));

        when(employeeRepository.existsByEmailIgnoreCase("ewa@salon.pl")).thenReturn(false);
        when(treatmentService.getEntity(1L)).thenReturn(manicure);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> {
            Employee saved = invocation.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        EmployeeResponse response = employeeService.create(request);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.firstName()).isEqualTo("Ewa");
        assertThat(response.treatmentIds()).containsExactly(1L);
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        EmployeeRequest request = new EmployeeRequest("Ewa", "Nowak", "ewa@salon.pl", Set.of(1L));
        when(employeeRepository.existsByEmailIgnoreCase("ewa@salon.pl")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.create(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("ewa@salon.pl");
    }
}

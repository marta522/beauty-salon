package pl.beautysalon.employee;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pl.beautysalon.common.BusinessRuleException;
import pl.beautysalon.common.ResourceNotFoundException;
import pl.beautysalon.treatment.Treatment;
import pl.beautysalon.treatment.TreatmentLookup;

/**
 * Zarządza pracownikami oraz ich powiązaniem z zabiegami, które mogą wykonywać.
 * Identyfikatory zabiegów są zamieniane na zarządzane encje przed zapisaniem pracownika.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class DefaultEmployeeService implements EmployeeService, EmployeeLookup {

    private static final String RESOURCE_NAME = "Employee";

    private final EmployeeRepository employeeRepository;
    private final TreatmentLookup treatmentLookup;

    @Override
    public EmployeeResponse create(EmployeeRequest request) {
        // E-mail pracownika musi być unikalny niezależnie od wielkości liter.
        if (employeeRepository.existsByEmailIgnoreCase(request.email())) {
            throw new BusinessRuleException("Employee with e-mail '" + request.email() + "' already exists");
        }
        Employee employee = new Employee();
        applyRequest(employee, request);
        return EmployeeResponse.from(employeeRepository.save(employee));
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getById(Long id) {
        return EmployeeResponse.from(getEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeResponse> findAll(Long treatmentId) {
        List<Employee> employees = treatmentId == null
                ? employeeRepository.findAll()
                : employeeRepository.findByTreatmentsId(treatmentId);
        return employees.stream().map(EmployeeResponse::from).toList();
    }

    @Override
    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = getEntity(id);
        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new BusinessRuleException("Employee with e-mail '" + request.email() + "' already exists");
        }
        applyRequest(employee, request);
        return EmployeeResponse.from(employeeRepository.save(employee));
    }

    @Override
    public void delete(Long id) {
        employeeRepository.delete(getEntity(id));
        employeeRepository.flush();
    }

    @Override
    @Transactional(readOnly = true)
    public Employee getEntity(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, id));
    }

    private void applyRequest(Employee employee, EmployeeRequest request) {
        employee.setFirstName(request.firstName().trim());
        employee.setLastName(request.lastName().trim());
        employee.setEmail(request.email().trim());
        employee.setTreatments(resolveTreatments(request.treatmentIds()));
    }

    private Set<Treatment> resolveTreatments(Set<Long> treatmentIds) {
        Set<Treatment> treatments = new HashSet<>();
        for (Long treatmentId : treatmentIds) {
            // Nieznane lub usunięte zabiegi zatrzymują operację wyjątkiem zasobu.
            treatments.add(treatmentLookup.getEntity(treatmentId));
        }
        return treatments;
    }
}

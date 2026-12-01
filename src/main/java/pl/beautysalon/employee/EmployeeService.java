package pl.beautysalon.employee;

import java.util.List;

public interface EmployeeService {

    EmployeeResponse create(EmployeeRequest request);

    EmployeeResponse getById(Long id);

    /**
     * @param treatmentId optional filter: only employees who perform the given treatment
     */
    List<EmployeeResponse> findAll(Long treatmentId);

    EmployeeResponse update(Long id, EmployeeRequest request);

    void delete(Long id);

    Employee getEntity(Long id);
}

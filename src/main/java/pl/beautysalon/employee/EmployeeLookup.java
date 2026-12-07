package pl.beautysalon.employee;

/**
 * Narrow contract used by other modules (appointments) to obtain an {@link Employee}.
 * It is separate from {@link EmployeeService}, so the REST-facing service does not expose JPA entities.
 */
public interface EmployeeLookup {

    /**
     * @throws pl.beautysalon.common.ResourceNotFoundException when no employee has the given id
     */
    Employee getEntity(Long id);
}

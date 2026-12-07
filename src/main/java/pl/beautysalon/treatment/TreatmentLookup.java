package pl.beautysalon.treatment;

/**
 * Narrow contract used by other modules (employees, appointments) to obtain a {@link Treatment}.
 * It is separate from {@link TreatmentService} on purpose: the REST-facing service does not expose
 * JPA entities, and clients depend only on the single method they need (Interface Segregation Principle).
 */
public interface TreatmentLookup {

    /**
     * @throws pl.beautysalon.common.ResourceNotFoundException when no treatment has the given id
     */
    Treatment getEntity(Long id);
}

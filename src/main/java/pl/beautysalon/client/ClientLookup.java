package pl.beautysalon.client;

/**
 * Narrow contract used by other modules (appointments) to obtain a {@link Client}.
 * It is separate from {@link ClientService}, so the REST-facing service does not expose JPA entities.
 */
public interface ClientLookup {

    /**
     * @throws pl.beautysalon.common.ResourceNotFoundException when no client has the given id
     */
    Client getEntity(Long id);
}

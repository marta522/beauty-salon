package pl.beautysalon.client;

import java.util.List;

public interface ClientService {

    ClientResponse register(ClientRequest request);

    ClientResponse getById(Long id);

    /**
     * @param lastName optional fragment of the last name; blank or null returns all clients
     */
    List<ClientResponse> findAll(String lastName);

    ClientResponse update(Long id, ClientRequest request);

    void delete(Long id);

    Client getEntity(Long id);
}

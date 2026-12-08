package pl.beautysalon.client;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import pl.beautysalon.common.BusinessRuleException;
import pl.beautysalon.common.ResourceNotFoundException;

/**
 * Zarządza klientami i zapewnia unikalność adresu e-mail w całym cyklu życia rekordu.
 * Operacje odczytu są jawnie tylko do odczytu, dzięki czemu nie uruchamiają zmian w bazie.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class DefaultClientService implements ClientService, ClientLookup {

    private static final String RESOURCE_NAME = "Client";

    private final ClientRepository clientRepository;

    @Override
    public ClientResponse register(ClientRequest request) {
        // Sprawdzamy e-mail bez uwzględniania wielkości liter, aby nie dopuścić duplikatów.
        if (clientRepository.existsByEmailIgnoreCase(request.email())) {
            throw new BusinessRuleException("Client with e-mail '" + request.email() + "' already exists");
        }
        Client client = new Client();
        applyRequest(client, request);
        return ClientResponse.from(clientRepository.save(client));
    }

    @Override
    @Transactional(readOnly = true)
    public ClientResponse getById(Long id) {
        return ClientResponse.from(getEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientResponse> findAll(String lastName) {
        List<Client> clients = (lastName == null || lastName.isBlank())
                ? clientRepository.findAll()
                : clientRepository.findByLastNameContainingIgnoreCase(lastName.trim());
        return clients.stream().map(ClientResponse::from).toList();
    }

    @Override
    public ClientResponse update(Long id, ClientRequest request) {
        Client client = getEntity(id);
        if (clientRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            throw new BusinessRuleException("Client with e-mail '" + request.email() + "' already exists");
        }
        applyRequest(client, request);
        return ClientResponse.from(clientRepository.save(client));
    }

    @Override
    public void delete(Long id) {
        clientRepository.delete(getEntity(id));
        clientRepository.flush();
    }

    @Override
    @Transactional(readOnly = true)
    public Client getEntity(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(RESOURCE_NAME, id));
    }

    private void applyRequest(Client client, ClientRequest request) {
        client.setFirstName(request.firstName().trim());
        client.setLastName(request.lastName().trim());
        client.setEmail(request.email().trim());
        client.setPhone(request.phone());
    }
}

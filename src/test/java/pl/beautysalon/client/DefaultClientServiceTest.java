package pl.beautysalon.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import pl.beautysalon.common.BusinessRuleException;
import pl.beautysalon.common.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
class DefaultClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private DefaultClientService clientService;

    private ClientRequest annaRequest() {
        return new ClientRequest("Anna", "Kowalska", "anna@mail.pl", "+48 600 100 200");
    }

    private Client client(Long id, String firstName, String lastName, String email) {
        Client client = new Client();
        client.setId(id);
        client.setFirstName(firstName);
        client.setLastName(lastName);
        client.setEmail(email);
        return client;
    }

    @Test
    @DisplayName("register saves a client when the e-mail is free")
    void register_whenEmailIsFree_savesAndReturnsResponse() {
        when(clientRepository.existsByEmailIgnoreCase("anna@mail.pl")).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenAnswer(invocation -> {
            Client saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        ClientResponse response = clientService.register(annaRequest());

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.firstName()).isEqualTo("Anna");
        assertThat(response.lastName()).isEqualTo("Kowalska");
        assertThat(response.email()).isEqualTo("anna@mail.pl");
    }

    @Test
    @DisplayName("register rejects a duplicated e-mail")
    void register_whenEmailAlreadyExists_throwsBusinessRuleException() {
        when(clientRepository.existsByEmailIgnoreCase("anna@mail.pl")).thenReturn(true);

        assertThatThrownBy(() -> clientService.register(annaRequest()))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("anna@mail.pl");

        verify(clientRepository, never()).save(any());
    }

    @Test
    @DisplayName("getById throws when the client does not exist")
    void getById_whenMissing_throwsResourceNotFoundException() {
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clientService.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("findAll with a last name fragment uses the filtered repository query")
    void findAll_withLastNameFragment_returnsOnlyMatchingClients() {
        Client kowalska = client(1L, "Anna", "Kowalska", "anna@mail.pl");
        when(clientRepository.findByLastNameContainingIgnoreCase("kow")).thenReturn(List.of(kowalska));

        List<ClientResponse> result = clientService.findAll("  kow ");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).lastName()).isEqualTo("Kowalska");
    }

    @Test
    @DisplayName("update rejects an e-mail that belongs to another client")
    void update_whenEmailUsedByAnotherClient_throwsBusinessRuleException() {
        Client existing = client(2L, "Maria", "Nowak", "maria@mail.pl");
        when(clientRepository.findById(2L)).thenReturn(Optional.of(existing));
        when(clientRepository.existsByEmailIgnoreCaseAndIdNot("anna@mail.pl", 2L)).thenReturn(true);

        assertThatThrownBy(() -> clientService.update(2L, annaRequest()))
                .isInstanceOf(BusinessRuleException.class);

        verify(clientRepository, never()).save(any());
    }
}

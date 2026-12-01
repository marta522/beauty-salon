package pl.beautysalon.client;

public record ClientResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone) {

    public static ClientResponse from(Client client) {
        return new ClientResponse(
                client.getId(),
                client.getFirstName(),
                client.getLastName(),
                client.getEmail(),
                client.getPhone());
    }
}

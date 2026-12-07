package pl.beautysalon.treatment;

/**
 * Wąski kontrakt używany przez inne moduły (pracowników, wizyty) do pobrania zabiegu {@link Treatment}.
 * Jest oddzielony od {@link TreatmentService} celowo: serwis udostępniany przez REST nie wystawia
 * encji JPA, a klienci zależą tylko od jednej metody, której potrzebują
 * (zasada segregacji interfejsów, Interface Segregation Principle).
 */
public interface TreatmentLookup {

    /**
     * @throws pl.beautysalon.common.ResourceNotFoundException gdy nie ma zabiegu o podanym id
     */
    Treatment getEntity(Long id);
}

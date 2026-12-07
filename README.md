# Beauty Salon: REST API salonu kosmetycznego z rezerwacjami

Projekt końcowy z przedmiotu *Zaawansowane programowanie w Javie*. Aplikacja Spring Boot udostępnia przez REST API
dane salonu kosmetycznego: zabiegi, pracowników, klientki oraz rezerwacje wizyt z automatycznym naliczaniem rabatów.

## Stack

Java 17, Spring Boot 3.3 (Web, Data JPA, Validation), Lombok, H2 (domyślnie) lub PostgreSQL (profil `postgres`),
JUnit 5, Mockito, MockMvc, Maven.

## Uruchomienie

```bash
mvn spring-boot:run                 # baza H2 w pamięci, aplikacja na http://localhost:8080
mvn test                            # testy jednostkowe i integracyjne
```

Konsola H2: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:salon`, użytkownik `sa`, hasło puste).

PostgreSQL (opcjonalnie):

```bash
docker compose up -d
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

Gotowe przykładowe żądania znajdują się w pliku [`requests.http`](requests.http).

## Podział pracy

| | Osoba A: oferta salonu | Osoba B: rezerwacje |
|---|---|---|
| Pakiety | `treatment`, `employee` | `client`, `appointment`, `appointment.pricing` |
| Encje (schemat danych) | `Treatment`, `Employee` (+ tabela łącząca `employee_treatments`) | `Client`, `Appointment` |
| Funkcjonalność REST API | CRUD zabiegów i pracowników, filtrowanie (`?name=`, `?treatmentId=`) | rejestracja klientek, rezerwacja wizyt, anulowanie i realizacja, historia klientki |
| Test jednostkowy | `DefaultTreatmentServiceTest`, `DefaultEmployeeServiceTest` | `DefaultAppointmentServiceTest`, `DiscountPriceCalculatorTest`, `DefaultClientServiceTest` |
| Test integracyjny | `TreatmentControllerIntegrationTest`, `EmployeeControllerIntegrationTest` | `AppointmentControllerIntegrationTest`, `ClientControllerIntegrationTest` |

Jedyna zależność między modułami to klucze obce `Appointment → Treatment/Employee`. Moduł B korzysta z modułu A wyłącznie
przez wąskie interfejsy `TreatmentLookup`, `EmployeeLookup` i `ClientLookup`, a nie przez serwisy wystawiane przez REST.

## Architektura

Każdy moduł ma tę samą warstwową strukturę:

```
Controller  ->  Service (interfejs + implementacja)  ->  Repository (Spring Data JPA)  ->  baza danych
  DTO (record) wejściowe/wyjściowe, encje nie wychodzą poza warstwę serwisu
```

Wspólne: `common` (`GlobalExceptionHandler`, `ResourceNotFoundException` -> 404, `BusinessRuleException` -> 409,
błędy walidacji -> 400).

## Reguły biznesowe rezerwacji

- Pracownik może być zarezerwowany tylko na zabieg, który wykonuje.
- Wizyty tego samego pracownika nie mogą się nakładać (kolejna może zaczynać się dokładnie po zakończeniu poprzedniej).
- Czas zakończenia = początek + czas trwania zabiegu.
- Data wizyty musi być w przyszłości.
- Anulować lub zrealizować można tylko wizytę w statusie `SCHEDULED`; anulowana wizyta zwalnia termin.
- Rabaty (wybierany jest najwyższy): **10%** na pierwszą wizytę klientki, **15%** po pięciu zrealizowanych wizytach.

## Zasady SOLID: konkretne przykłady w kodzie

| Zasada | Gdzie w kodzie |
|---|---|
| **S**: jedna odpowiedzialność | Kontroler tylko obsługuje HTTP, serwis ma logikę, repozytorium dostęp do danych. Wyliczanie ceny wydzielone do `DiscountPriceCalculator`. Obsługa błędów w `GlobalExceptionHandler`. |
| **O**: otwarte na rozszerzenia, zamknięte na modyfikacje | `DiscountStrategy` (`FirstVisitDiscount`, `LoyaltyDiscount`). Nowa promocja to nowa klasa z `@Component`, bez zmian w `DefaultAppointmentService` ani `DiscountPriceCalculator`. |
| **L**: podstawialność Liskov | Każda implementacja `DiscountStrategy` zwraca ułamek 0..1 (lub 0), więc kalkulator działa tak samo z dowolną z nich (`DiscountPriceCalculatorTest`). |
| **I**: segregacja interfejsów | Małe, wyspecjalizowane interfejsy: `PriceCalculator`, `DiscountStrategy`, osobne `TreatmentService`, `EmployeeService`, `ClientService`, `AppointmentService`. Serwisy REST nie wystawiają encji JPA: dostęp do encji dla innych modułów jest w wąskich interfejsach `TreatmentLookup`, `EmployeeLookup`, `ClientLookup` (jedna metoda `getEntity`). |
| **D**: odwracanie zależności | `DefaultAppointmentService` zależy od interfejsów (`ClientLookup`, `EmployeeLookup`, `TreatmentLookup`, `PriceCalculator`), a nie od implementacji, dlatego w testach można je podmienić na mocki. |

## Testy

- **Jednostkowe** (JUnit 5 + Mockito): logika serwisów bez bazy danych, np. odrzucenie nakładającej się wizyty
  (`DefaultAppointmentServiceTest`), duplikat nazwy zabiegu (`DefaultTreatmentServiceTest`), duplikat e-maila klientki (`DefaultClientServiceTest`),
  rabaty (`DiscountPriceCalculatorTest`).
- **Integracyjne** (`@SpringBootTest` + MockMvc + H2): pełna ścieżka Controller -> Service -> Repository -> baza,
  np. `POST /api/appointments` z rabatem 10% i konfliktem terminów (`AppointmentControllerIntegrationTest`),
  `POST` + `GET /api/treatments` (`TreatmentControllerIntegrationTest`), `POST` + `GET /api/employees` z filtrem zabiegu
  (`EmployeeControllerIntegrationTest`), `POST` + `GET /api/clients` (`ClientControllerIntegrationTest`). Każdy test działa w transakcji wycofywanej po zakończeniu.

## Workflow Git (do oceny)

1. Gałąź `main` jest chroniona, zmiany trafiają do niej wyłącznie przez Pull Request z review drugiej osoby
   (szablon: `.github/pull_request_template.md`).
2. Gałąź na każdą funkcjonalność, np. `feature/treatment-crud`, `feature/employee-crud`, `feature/client-registration`,
   `feature/appointment-booking`, `feature/discount-strategies`.
3. Małe commity z jednoznacznym komunikatem, rozłożone w czasie, np.:
   - `Add Treatment entity and repository`
   - `Implement TreatmentService with duplicate name validation`
   - `Add unit tests for TreatmentService`
   - `Add overlapping time slot check to appointment booking`
4. Każda osoba commituje ze swojego konta (`git config user.name`, `git config user.email`).

## Endpointy

| Metoda | Ścieżka | Opis |
|---|---|---|
| POST | `/api/treatments` | dodanie zabiegu |
| GET | `/api/treatments`, `/api/treatments/{id}` | lista (filtr `name`) / szczegóły |
| PUT / DELETE | `/api/treatments/{id}` | edycja / usunięcie |
| POST | `/api/employees` | dodanie pracownika z listą wykonywanych zabiegów |
| GET | `/api/employees`, `/api/employees/{id}` | lista (filtr `treatmentId`) / szczegóły |
| PUT / DELETE | `/api/employees/{id}` | edycja / usunięcie |
| POST | `/api/clients` | rejestracja klientki |
| GET | `/api/clients`, `/api/clients/{id}` | lista (filtr `lastName`) / szczegóły |
| PUT / DELETE | `/api/clients/{id}` | edycja / usunięcie |
| POST | `/api/appointments` | rezerwacja wizyty |
| GET | `/api/appointments/{id}` | szczegóły wizyty |
| GET | `/api/appointments/client/{clientId}` | historia wizyt klientki |
| PATCH | `/api/appointments/{id}/cancel` | anulowanie wizyty |
| PATCH | `/api/appointments/{id}/complete` | oznaczenie wizyty jako zrealizowanej |

## Pomysły na rozbudowę

Godziny pracy salonu i grafik pracowników, powiadomienia e-mail, paginacja list, Spring Security, dokumentacja OpenAPI (springdoc).

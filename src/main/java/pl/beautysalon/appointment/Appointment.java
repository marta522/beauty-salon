package pl.beautysalon.appointment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.beautysalon.client.Client;
import pl.beautysalon.employee.Employee;
import pl.beautysalon.treatment.Treatment;

/**
 * Encja rezerwacji łącząca klienta, pracownika i zabieg w określonym przedziale czasu.
 * Nowa wizyta rozpoczyna się ze statusem zaplanowanym.
 */
@Entity
@Table(name = "appointments")
@Getter
@Setter
@NoArgsConstructor
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "treatment_id")
    private Treatment treatment;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal finalPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AppointmentStatus status;

    public Appointment(Client client, Employee employee, Treatment treatment,
                       LocalDateTime startTime, LocalDateTime endTime, BigDecimal finalPrice) {
        this.client = client;
        this.employee = employee;
        this.treatment = treatment;
        this.startTime = startTime;
        this.endTime = endTime;
        this.finalPrice = finalPrice;
        this.status = AppointmentStatus.SCHEDULED;
    }
}

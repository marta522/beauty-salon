package pl.beautysalon.appointment;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    /**
     * Checks whether the employee already has an appointment with the given status
     * that overlaps the interval [start, end).
     */
    @Query("""
            select count(a) > 0 from Appointment a
            where a.employee.id = :employeeId
              and a.status = :status
              and a.startTime < :end
              and a.endTime > :start
            """)
    boolean existsOverlapping(@Param("employeeId") Long employeeId,
                              @Param("start") LocalDateTime start,
                              @Param("end") LocalDateTime end,
                              @Param("status") AppointmentStatus status);

    long countByClientIdAndStatus(Long clientId, AppointmentStatus status);

    List<Appointment> findByClientIdOrderByStartTimeDesc(Long clientId);
}

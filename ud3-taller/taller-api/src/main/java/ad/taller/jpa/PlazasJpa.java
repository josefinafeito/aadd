package ad.taller.jpa;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.LocalDate;
import java.util.Optional;

/** @Lock(PESSIMISTIC_WRITE) es el SELECT … FOR UPDATE de la UD2, dicho con una anotación. */
public interface PlazasJpa extends JpaRepository<PlazasEntidad, LocalDate> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PlazasEntidad> findByFecha(LocalDate fecha);
}

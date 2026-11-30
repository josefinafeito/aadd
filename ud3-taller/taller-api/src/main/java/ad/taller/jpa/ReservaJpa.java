package ad.taller.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Tres formas de pedir datos con Spring Data:
 *  - findByReferencia: consulta derivada del nombre del método;
 *  - las dos @Query: JPQL escrito a mano, con JOIN FETCH para traer el cliente en la MISMA consulta.
 * Sin el JOIN FETCH, listar 180 reservas serían 1 consulta de reservas + 180 de clientes: el N+1.
 */
public interface ReservaJpa extends JpaRepository<ReservaEntidad, Long> {

    Optional<ReservaEntidad> findByReferencia(String referencia);

    @Query("SELECT r FROM ReservaEntidad r JOIN FETCH r.cliente ORDER BY r.referencia")
    List<ReservaEntidad> todasConCliente();

    @Query("SELECT r FROM ReservaEntidad r JOIN FETCH r.cliente WHERE r.fecha = :dia ORDER BY r.referencia")
    List<ReservaEntidad> deFechaConCliente(LocalDate dia);

    /**
     * ACTIVIDAD 5 · Las reservas de «minimo» personas o más. Es una consulta derivada: Spring Data la
     * escribe sola a partir del nombre. Funciona… y hace una consulta de más por cada cliente distinto.
     * La prueba Actividad5Test cuenta las consultas: hay que dejarla en UNA.
     */
    List<ReservaEntidad> findByPersonasGreaterThanEqualOrderByReferencia(int minimo);
}

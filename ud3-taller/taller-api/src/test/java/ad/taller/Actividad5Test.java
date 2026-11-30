package ad.taller;

import ad.taller.dominio.Reserva;
import ad.taller.jpa.RepositorioReservasJpa;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * ACTIVIDAD 5 · TOCAR. El problema N+1, contado. dePersonas(5) devuelve las 64 reservas de cinco o
 * más personas, y lo hace bien… con 22 consultas: una para las reservas y una más por cada uno de
 * los 21 clientes distintos. Esta prueba cuenta las consultas que Hibernate envía y exige UNA.
 * Quita el @Disabled, lee el número que sale en el fallo y arregla la consulta de ReservaJpa.
 */
@Disabled("actividad 5: quita esta línea para empezar")
@SpringBootTest
@ActiveProfiles({"test", "jpa"})
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:actividad5;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.jpa.properties.hibernate.generate_statistics=true"})
class Actividad5Test {

    @Autowired RepositorioReservasJpa repositorio;
    @Autowired EntityManagerFactory emf;

    @Test
    @DisplayName("Las 64 reservas grandes llegan con su cliente en UNA sola consulta")
    void sinNMasUno() {
        Statistics cuenta = emf.unwrap(SessionFactory.class).getStatistics();
        cuenta.clear();

        List<Reserva> grandes = repositorio.dePersonas(5);

        assertEquals(64, grandes.size());
        assertTrue(grandes.stream().allMatch(r -> r.personas() >= 5 && r.cliente() != null));
        long consultas = cuenta.getPrepareStatementCount();
        assertEquals(1, consultas, "Hibernate ha enviado " + consultas + " consultas: una para las reservas "
                + "y una más por cada cliente distinto. Eso es el N+1.");
    }
}

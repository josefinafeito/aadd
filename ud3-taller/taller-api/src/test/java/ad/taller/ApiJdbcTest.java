package ad.taller;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

/** El mismo contrato, con el repositorio JDBC de la UD2 detrás. Ni una prueba cambia. */
@ActiveProfiles({"test", "jdbc"})
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:tallerJdbc;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1")
class ApiJdbcTest extends ApiContrato { }

package ad.taller;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

/** El contrato, con JPA detrás. Cada clase de pruebas usa su propia base H2, para no pisarse. */
@ActiveProfiles({"test", "jpa"})
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:tallerJpa;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1")
class ApiJpaTest extends ApiContrato { }

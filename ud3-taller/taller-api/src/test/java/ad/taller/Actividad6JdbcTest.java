package ad.taller;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ACTIVIDAD 6 · la comprobación que el agente casi nunca hace sola: lo que añadió para JPA no puede
 * romper el arranque con el perfil jdbc. Si la ruta nueva depende de un repositorio de Spring Data,
 * tiene que existir solo con el perfil jpa.
 */
@Disabled("actividad 6: quita esta línea para empezar")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "jdbc"})
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:actividad6jdbc;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1")
class Actividad6JdbcTest {

    @Autowired MockMvc mvc;

    @Test
    @DisplayName("Con el perfil jdbc la aplicación sigue arrancando y la API de siempre sigue respondiendo")
    void elPerfilJdbcSigueVivo() throws Exception {
        mvc.perform(get("/api/reservas")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(180)));
    }
}

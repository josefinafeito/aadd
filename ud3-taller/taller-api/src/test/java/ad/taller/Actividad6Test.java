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
 * ACTIVIDAD 6 · DIRIGIR. El cambio lo pide cada uno a un agente: «los días con más personas
 * reservadas», como GET /api/ocupacion?top=N, con una consulta JPQL que agrupe y sume en la base.
 * Esta prueba es el juez. La lista de comprobación del cuaderno dice qué más hay que mirar aunque pase:
 * entre otras cosas, que la aplicación siga arrancando con el perfil jdbc (Actividad6JdbcTest).
 */
@Disabled("actividad 6: quita esta línea para empezar")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "jpa"})
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:actividad6;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1")
class Actividad6Test {

    @Autowired MockMvc mvc;

    @Test
    @DisplayName("Los dos días con más personas: el 29 de octubre (24) y el 18 de septiembre (22)")
    void losDosPrimeros() throws Exception {
        mvc.perform(get("/api/ocupacion").param("top", "2"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$", hasSize(2)))
           .andExpect(jsonPath("$[0].fecha").value("2026-10-29"))
           .andExpect(jsonPath("$[0].personas").value(24))
           .andExpect(jsonPath("$[1].fecha").value("2026-09-18"))
           .andExpect(jsonPath("$[1].personas").value(22));
    }

    @Test
    @DisplayName("Con top=5 llegan cinco días, de más a menos personas")
    void cincoOrdenados() throws Exception {
        mvc.perform(get("/api/ocupacion").param("top", "5"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$", hasSize(5)))
           .andExpect(jsonPath("$[2].personas").value(20))
           .andExpect(jsonPath("$[4].personas").value(20));
    }
}

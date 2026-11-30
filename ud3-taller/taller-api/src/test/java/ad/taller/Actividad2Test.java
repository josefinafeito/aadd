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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ACTIVIDAD 2 · TOCAR. Una ruta nueva en la API: GET /api/resumen/{fecha}, que devuelve cuántas
 * reservas hay ese día, cuántas personas suman y cuántas plazas quedan. Quita el @Disabled, mira
 * cómo falla (404: la ruta no existe) y añade el método en ReservasController hasta que pase.
 * Todo lo que necesitas ya está en el repositorio y en las operaciones: no hace falta SQL nuevo.
 */
@Disabled("actividad 2: quita esta línea para empezar")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles({"test", "jpa"})
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:actividad2;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1")
class Actividad2Test {

    @Autowired MockMvc mvc;

    @Test
    @DisplayName("El 5 de noviembre hay 2 reservas, 9 personas y quedan 21 plazas")
    void resumenDeUnDiaConReservas() throws Exception {
        mvc.perform(get("/api/resumen/2026-11-05"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.fecha").value("2026-11-05"))
           .andExpect(jsonPath("$.reservas").value(2))
           .andExpect(jsonPath("$.personas").value(9))
           .andExpect(jsonPath("$.libres").value(21));
    }

    @Test
    @DisplayName("Un día sin reservas no es un error: 0 reservas, 0 personas y las 30 plazas libres")
    void resumenDeUnDiaVacio() throws Exception {
        mvc.perform(get("/api/resumen/2030-01-01"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.reservas").value(0))
           .andExpect(jsonPath("$.personas").value(0))
           .andExpect(jsonPath("$.libres").value(30));
    }
}

package ad.taller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * El contrato de la API, escrito UNA vez. Las dos clases de abajo lo heredan: una lo ejecuta con
 * el perfil jpa y otra con el jdbc. Si las dos pasan, la API es la misma con las dos capas de datos,
 * que es toda la idea del Repositorio como frontera.
 */
@SpringBootTest
@AutoConfigureMockMvc
abstract class ApiContrato {

    @Autowired MockMvc mvc;

    @Test
    @DisplayName("GET /api/reservas devuelve las 180 reservas con su cliente")
    void listar() throws Exception {
        mvc.perform(get("/api/reservas"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$", hasSize(180)))
           .andExpect(jsonPath("$[0].id").value("R001"))
           .andExpect(jsonPath("$[0].cliente").value("David Rey"));
    }

    @Test
    @DisplayName("GET /api/reservas/R042 trae la reserva entera; una que no existe es 404")
    void una() throws Exception {
        mvc.perform(get("/api/reservas/R042"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.cliente").value("Talleres \"O Rápido\" & Cía"))
           .andExpect(jsonPath("$.fecha").value("2026-11-05"))
           .andExpect(jsonPath("$.personas").value(3));
        mvc.perform(get("/api/reservas/R999")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /api/reservas?fecha= filtra por día")
    void porFecha() throws Exception {
        mvc.perform(get("/api/reservas").param("fecha", "2026-11-05"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$[*].fecha", everyItem(is("2026-11-05"))))
           .andExpect(jsonPath("$[*].id", hasItem("R042")));
    }

    @Test
    @DisplayName("POST crea la reserva (201), descuenta plazas, y DELETE la anula (204) devolviéndolas")
    void crearYAnular() throws Exception {
        int antes = libres("2027-01-20");
        mvc.perform(post("/api/reservas").contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":\"R700\",\"cliente\":\"Cliente de prueba\",\"fecha\":\"2027-01-20\",\"personas\":4}"))
           .andExpect(status().isCreated())
           .andExpect(header().string("Location", "/api/reservas/R700"))
           .andExpect(jsonPath("$.id").value("R700"));
        mvc.perform(get("/api/plazas/2027-01-20")).andExpect(jsonPath("$.libres").value(antes - 4));
        mvc.perform(delete("/api/reservas/R700")).andExpect(status().isNoContent());
        mvc.perform(get("/api/plazas/2027-01-20")).andExpect(jsonPath("$.libres").value(antes));
        mvc.perform(delete("/api/reservas/R700")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST con datos no válidos es 400 y dice qué campo falla")
    void noValida() throws Exception {
        mvc.perform(post("/api/reservas").contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":\"R1124\",\"cliente\":\"\",\"fecha\":\"2027-01-20\",\"personas\":0}"))
           .andExpect(status().isBadRequest())
           .andExpect(jsonPath("$.campos.id").exists())
           .andExpect(jsonPath("$.campos.cliente").exists())
           .andExpect(jsonPath("$.campos.personas").exists());
    }

    @Test
    @DisplayName("POST sin plazas suficientes es 409 y no cambia nada")
    void sinPlazas() throws Exception {
        // Un día nuevo tiene 30 plazas: se ocupan 28 y después se piden 3.
        mvc.perform(post("/api/reservas").contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":\"R702\",\"cliente\":\"Cliente de prueba\",\"fecha\":\"2027-01-21\",\"personas\":28}"))
           .andExpect(status().isCreated());
        mvc.perform(post("/api/reservas").contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":\"R701\",\"cliente\":\"Cliente de prueba\",\"fecha\":\"2027-01-21\",\"personas\":3}"))
           .andExpect(status().isConflict())
           .andExpect(jsonPath("$.error", containsString("plazas")));
        mvc.perform(get("/api/plazas/2027-01-21")).andExpect(jsonPath("$.libres").value(2));
        mvc.perform(get("/api/reservas/R701")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST con una referencia que ya existe es 409")
    void repetida() throws Exception {
        mvc.perform(post("/api/reservas").contentType(MediaType.APPLICATION_JSON)
                .content("{\"id\":\"R001\",\"cliente\":\"Otro\",\"fecha\":\"2027-01-22\",\"personas\":1}"))
           .andExpect(status().isConflict());
    }

    int libres(String dia) throws Exception {
        String json = mvc.perform(get("/api/plazas/" + dia)).andReturn().getResponse().getContentAsString();
        return Integer.parseInt(json.replaceAll(".*\"libres\":(\\d+).*", "$1"));
    }
}

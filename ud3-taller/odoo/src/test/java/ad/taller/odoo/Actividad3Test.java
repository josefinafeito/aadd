package ad.taller.odoo;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * ACTIVIDAD 3 · DIRIGIR. El juez de lo que devuelva el agente. Necesita un Odoo escuchando: el
 * simulador (python3 odoo_simulado.py) o el vuestro de SGE (variables ODOO_URL, ODOO_DB…).
 * Los contactos de prueba llevan un prefijo único y se borran al terminar: no ensucia nada.
 */
@Disabled("actividad 3: quita esta línea para empezar")
class Actividad3Test {

    ClienteOdoo odoo;
    String prefijo;
    List<Object> losDePrueba;

    @BeforeEach
    void conectar() throws Exception {
        odoo = Conexion.abrir();
        prefijo = "AD-PRUEBA-" + System.currentTimeMillis();
        losDePrueba = List.of(List.of("name", "ilike", prefijo));
    }

    @AfterEach
    void limpiar() throws Exception {
        List<Integer> ids = new ArrayList<>();
        for (Map<String, Object> c : odoo.buscarLeer("res.partner", losDePrueba, List.of("name"))) ids.add((Integer) c.get("id"));
        if (!ids.isEmpty()) odoo.eliminar("res.partner", ids);
    }

    @Test
    @DisplayName("Crea los que faltan, una sola vez cada uno, aunque el nombre venga repetido")
    void creaLosQueFaltan() throws Exception {
        List<String> nombres = List.of(prefijo + " Uno", prefijo + " Dos & Cía", prefijo + " \"Tres\"", prefijo + " Uno");

        assertEquals(3, SincronizarClientes.sincronizar(odoo, nombres), "son cuatro nombres, pero uno está repetido");
        assertEquals(3, odoo.contar("res.partner", losDePrueba));
    }

    @Test
    @DisplayName("Ejecutarlo dos veces no duplica nada: la segunda vez crea 0")
    void dosVecesNoDuplica() throws Exception {
        List<String> nombres = List.of(prefijo + " Uno", prefijo + " Dos & Cía");

        assertEquals(2, SincronizarClientes.sincronizar(odoo, nombres));
        assertEquals(0, SincronizarClientes.sincronizar(odoo, nombres), "la segunda vez no hay nada que crear");
        assertEquals(2, odoo.contar("res.partner", losDePrueba));
    }

    @Test
    @DisplayName("Los nombres llegan intactos, con sus comillas y su &")
    void nombresIntactos() throws Exception {
        List<String> nombres = List.of(prefijo + " Dos & Cía", prefijo + " \"Tres\"");
        SincronizarClientes.sincronizar(odoo, nombres);

        Set<String> enOdoo = new TreeSet<>();
        for (Map<String, Object> c : odoo.buscarLeer("res.partner", losDePrueba, List.of("name"))) enOdoo.add((String) c.get("name"));
        assertEquals(new TreeSet<>(nombres), enOdoo);
    }
}

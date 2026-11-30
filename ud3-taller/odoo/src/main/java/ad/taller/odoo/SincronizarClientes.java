package ad.taller.odoo;

import java.util.List;

/**
 * Lleva los clientes del taller a Odoo como contactos (modelo res.partner).
 *
 * ACTIVIDAD 3 · DIRIGIR. Este método lo escribe un agente, con vuestro encargo, y lo juzga
 * Actividad3Test. La condición difícil: ejecutarlo dos veces no puede duplicar ningún contacto.
 */
public final class SincronizarClientes {

    private SincronizarClientes() { }

    /** Crea en Odoo los clientes que todavía no existan. Devuelve cuántos ha creado. */
    public static int sincronizar(ClienteOdoo odoo, List<String> nombres) throws Exception {
        throw new UnsupportedOperationException("pendiente: actividad 3");
    }
}

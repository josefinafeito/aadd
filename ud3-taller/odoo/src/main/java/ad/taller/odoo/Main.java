package ad.taller.odoo;

import java.util.List;
import java.util.Map;

/**
 * El conector con Odoo, en marcha. Odoo no se consulta con SQL ni con JPA: se le habla por la red,
 * con XML-RPC, y él decide qué deja ver y qué no. Es acceso a datos igual, pero los datos son de otro.
 *
 * Antes de ejecutar:   python3 odoo_simulado.py        (o vuestro Odoo de SGE arrancado)
 * Ejecutar:            mvn -q compile exec:java
 * Probar:              mvn test
 *
 * Qué hace: se autentica, cuenta los contactos, lista sus nombres y busca uno por nombre.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        ClienteOdoo odoo = Conexion.abrir();
        System.out.println("Autenticado en Odoo con uid " + odoo.uid());

        int cuantos = odoo.contar("res.partner", List.of());
        System.out.println("Contactos en Odoo: " + cuantos);

        for (Map<String, Object> contacto : odoo.buscarLeer("res.partner", List.of(), List.of("name", "email"))) {
            System.out.println("  " + contacto.get("id") + " · " + contacto.get("name") + " · " + contacto.get("email"));
        }

        List<Object> soloTalleres = List.of(List.of("name", "ilike", "taller"));
        System.out.println("Con «taller» en el nombre: " + odoo.contar("res.partner", soloTalleres));
    }
}

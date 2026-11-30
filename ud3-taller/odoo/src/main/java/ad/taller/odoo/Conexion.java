package ad.taller.odoo;

/**
 * A qué Odoo se conecta el conector. Igual que con la base de datos: los datos vienen del ENTORNO.
 * Sin variables, se conecta al simulador (odoo_simulado.py), que escucha en dos puertos.
 * Con vuestro Odoo de SGE: ODOO_URL=http://localhost:8069, ODOO_DB, ODOO_USER y ODOO_PASSWORD.
 */
public final class Conexion {

    private Conexion() { }

    public static ClienteOdoo abrir() throws Exception {
        String url = System.getenv("ODOO_URL");
        if (url == null || url.isBlank()) {                       // el simulador: un puerto por servicio
            return new ClienteOdoo("http://localhost:8069/xmlrpc/2/common", "http://localhost:8070/xmlrpc/2/object",
                    "taller", "admin", "admin");
        }
        return new ClienteOdoo(url + "/xmlrpc/2/common", url + "/xmlrpc/2/object",   // Odoo de verdad: el mismo puerto
                env("ODOO_DB", "taller"), env("ODOO_USER", "admin"), env("ODOO_PASSWORD", "admin"));
    }

    private static String env(String clave, String porDefecto) {
        String v = System.getenv(clave);
        return v == null || v.isBlank() ? porDefecto : v;
    }
}

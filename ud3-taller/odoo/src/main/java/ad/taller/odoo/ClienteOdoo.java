package ad.taller.odoo;

import java.util.*;

/**
 * Conector con Odoo por XML-RPC. Acceso a datos remotos: no es JDBC ni ORM.
 * Odoo expone dos endpoints: uno para autenticar y otro para operar sobre los modelos.
 * En clase el transporte es la librería Apache XML-RPC; aquí, un cliente propio equivalente.
 */
public class ClienteOdoo {

    private final XmlRpc common, object;
    private final String db, password;
    private final int uid;

    public ClienteOdoo(String urlCommon, String urlObject, String db, String usuario, String password) throws Exception {
        this.db = db;
        this.password = password;
        this.common = new XmlRpc(urlCommon);
        this.object = new XmlRpc(urlObject);
        Object res = common.call("authenticate", List.of(db, usuario, password, Map.of()));
        if (!(res instanceof Integer id) || id == 0)
            throw new IllegalStateException("Autenticación fallida en Odoo");
        this.uid = (Integer) res;
    }

    public int uid() { return uid; }

    /** La puerta única de la API de Odoo: execute_kw(modelo, método, args, kwargs). */
    public Object ejecutar(String modelo, String metodo, List<Object> args, Map<String, Object> kwargs) throws Exception {
        return object.call("execute_kw",
                List.of(db, uid, password, modelo, metodo, args, kwargs == null ? Map.of() : kwargs));
    }

    public int contar(String modelo, List<Object> dominio) throws Exception {
        return (Integer) ejecutar(modelo, "search_count", List.of(dominio), null);
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> buscarLeer(String modelo, List<Object> dominio, List<String> campos) throws Exception {
        Object res = ejecutar(modelo, "search_read", List.of(dominio), Map.of("fields", campos));
        return (List<Map<String, Object>>) (List<?>) res;
    }

    public int crear(String modelo, Map<String, Object> valores) throws Exception {
        return (Integer) ejecutar(modelo, "create", List.of(valores), null);
    }

    public boolean escribir(String modelo, List<Integer> ids, Map<String, Object> valores) throws Exception {
        return (Boolean) ejecutar(modelo, "write", List.of(new ArrayList<Object>(ids), valores), null);
    }

    public boolean eliminar(String modelo, List<Integer> ids) throws Exception {
        return (Boolean) ejecutar(modelo, "unlink", List.of(new ArrayList<Object>(ids)), null);
    }
}

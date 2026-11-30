package ad.taller.jdbc;

import ad.taller.dominio.PersistenciaException;
import ad.taller.dominio.Reserva;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * La carga inicial de la UD2, sin cambios: JDBC puro sobre el DataSource que ahora crea Spring.
 * Vale para los dos perfiles porque no sabe nada de JPA: solo tablas.
 */
public final class CargaInicial {

    public static final int AFORO_POR_DIA = 30;

    private CargaInicial() { }

    public static List<Reserva> leerJson(Path fichero) throws IOException {
        ObjectMapper json = new ObjectMapper().registerModule(new JavaTimeModule());
        return List.of(json.readValue(fichero.toFile(), Reserva[].class));
    }

    public static int cargar(DataSource ds, List<Reserva> reservas) {
        try (Connection con = ds.getConnection()) {
            con.setAutoCommit(false);
            try {
                Map<String, Long> ids = new HashMap<>();
                TreeSet<String> nombres = new TreeSet<>();
                for (Reserva r : reservas) nombres.add(r.cliente());
                for (String nombre : nombres) ids.put(nombre, RepositorioReservasJdbc.idDeCliente(con, nombre));
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO reserva (referencia, cliente_id, fecha, personas) VALUES (?, ?, ?, ?)")) {
                    for (Reserva r : reservas) {
                        ps.setString(1, r.id()); ps.setLong(2, ids.get(r.cliente()));
                        ps.setObject(3, r.fecha()); ps.setInt(4, r.personas());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                Map<LocalDate, Integer> ocupadas = new HashMap<>();
                for (Reserva r : reservas) ocupadas.merge(r.fecha(), r.personas(), Integer::sum);
                try (PreparedStatement ps = con.prepareStatement("INSERT INTO plazas (fecha, libres) VALUES (?, ?)")) {
                    for (Map.Entry<LocalDate, Integer> dia : ocupadas.entrySet()) {
                        ps.setObject(1, dia.getKey()); ps.setInt(2, AFORO_POR_DIA - dia.getValue()); ps.addBatch();
                    }
                    ps.executeBatch();
                }
                int filas;
                try (Statement st = con.createStatement(); var rs = st.executeQuery("SELECT count(*) FROM reserva")) { rs.next(); filas = rs.getInt(1); }
                if (filas != reservas.size()) throw new SQLException("Leídas " + reservas.size() + " y guardadas " + filas);
                con.commit();
                return filas;
            } catch (SQLException e) {
                con.rollback();
                throw new PersistenciaException("cargar las reservas iniciales", e);
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("abrir la conexión para la carga", e);
        }
    }
}

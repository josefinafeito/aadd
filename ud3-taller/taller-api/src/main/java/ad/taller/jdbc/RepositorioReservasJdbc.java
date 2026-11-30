package ad.taller.jdbc;

import ad.taller.dominio.PersistenciaException;
import ad.taller.dominio.ReferenciaRepetidaException;
import ad.taller.dominio.Repositorio;
import ad.taller.dominio.Reserva;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * El repositorio JDBC de la UD2, con deFecha ya implementado (actividad 2 de la UD2).
 * Lo único nuevo son dos anotaciones: @Component para que Spring lo construya y
 * @Profile("jdbc") para que solo exista cuando se arranca con ese perfil.
 * El DataSource ya no lo crea Conexion: lo crea Spring con application.yml y lo inyecta aquí.
 */
@Component
@Profile("jdbc")
public class RepositorioReservasJdbc implements Repositorio<Reserva> {

    private static final String SELECT =
            "SELECT r.referencia, c.nombre, r.fecha, r.personas FROM reserva r JOIN cliente c ON c.id = r.cliente_id ";

    private final DataSource ds;

    public RepositorioReservasJdbc(DataSource ds) { this.ds = ds; }

    @Override
    public List<Reserva> cargarTodos() {
        try (Connection con = ds.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(SELECT + "ORDER BY r.referencia")) {
            List<Reserva> lista = new ArrayList<>();
            while (rs.next()) lista.add(fila(rs));
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("cargar las reservas", e);
        }
    }

    @Override
    public Optional<Reserva> buscar(String id) {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + "WHERE r.referencia = ?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(fila(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("buscar la reserva " + id, e);
        }
    }

    @Override
    public List<Reserva> deFecha(LocalDate dia) {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT + "WHERE r.fecha = ? ORDER BY r.referencia")) {
            ps.setObject(1, dia);
            try (ResultSet rs = ps.executeQuery()) {
                List<Reserva> lista = new ArrayList<>();
                while (rs.next()) lista.add(fila(rs));
                return lista;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("buscar las reservas del " + dia, e);
        }
    }

    @Override
    public void guardar(Reserva r) {
        try (Connection con = ds.getConnection()) {
            long clienteId = idDeCliente(con, r.cliente());
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO reserva (referencia, cliente_id, fecha, personas) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, r.id()); ps.setLong(2, clienteId); ps.setObject(3, r.fecha()); ps.setInt(4, r.personas());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) throw new ReferenciaRepetidaException(r.id());
            throw new PersistenciaException("guardar la reserva " + r.id(), e);
        }
    }

    @Override
    public boolean eliminar(String id) {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM reserva WHERE referencia = ?")) {
            ps.setString(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new PersistenciaException("eliminar la reserva " + id, e);
        }
    }

    static long idDeCliente(Connection con, String nombre) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT id FROM cliente WHERE nombre = ?")) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getLong(1); }
        }
        try (PreparedStatement ps = con.prepareStatement("INSERT INTO cliente (nombre) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre);
            ps.executeUpdate();
            try (ResultSet claves = ps.getGeneratedKeys()) { claves.next(); return claves.getLong(1); }
        }
    }

    static Reserva fila(ResultSet rs) throws SQLException {
        return new Reserva(rs.getString("referencia").trim(), rs.getString("nombre"),
                rs.getObject("fecha", LocalDate.class), rs.getInt("personas"));
    }
}

package ad.taller.jdbc;

import ad.taller.dominio.*;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;

/**
 * Reservar y anular con la transacción escrita a mano, como en la UD2 (actividad 3 incluida).
 * Compáralo con OperacionesJpa: hace lo mismo con @Transactional y sin un solo commit a la vista.
 */
@Service
@Profile("jdbc")
public class OperacionesJdbc implements OperacionesReserva {

    private final DataSource ds;

    public OperacionesJdbc(DataSource ds) { this.ds = ds; }

    @Override
    public Reserva reservar(Reserva r) {
        try (Connection con = ds.getConnection()) {
            con.setAutoCommit(false);
            try {
                int libres = plazasLibresBloqueando(con, r.fecha());
                if (libres < r.personas()) {
                    con.rollback();
                    throw new SinPlazasException(r.fecha(), libres, r.personas());
                }
                try (PreparedStatement ps = con.prepareStatement("UPDATE plazas SET libres = libres - ? WHERE fecha = ?")) {
                    ps.setInt(1, r.personas()); ps.setObject(2, r.fecha()); ps.executeUpdate();
                }
                long clienteId = RepositorioReservasJdbc.idDeCliente(con, r.cliente());
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO reserva (referencia, cliente_id, fecha, personas) VALUES (?, ?, ?, ?)")) {
                    ps.setString(1, r.id()); ps.setLong(2, clienteId); ps.setObject(3, r.fecha()); ps.setInt(4, r.personas());
                    ps.executeUpdate();
                }
                con.commit();
                return r;
            } catch (SQLException e) {
                con.rollback();
                if ("23505".equals(e.getSQLState())) throw new ReferenciaRepetidaException(r.id());
                throw new PersistenciaException("reservar " + r.id(), e);
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("abrir la conexión para reservar", e);
        }
    }

    @Override
    public boolean anular(String id) {
        try (Connection con = ds.getConnection()) {
            con.setAutoCommit(false);
            try {
                LocalDate fecha; int personas;
                try (PreparedStatement ps = con.prepareStatement("SELECT fecha, personas FROM reserva WHERE referencia = ? FOR UPDATE")) {
                    ps.setString(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) { con.rollback(); return false; }
                        fecha = rs.getObject("fecha", LocalDate.class); personas = rs.getInt("personas");
                    }
                }
                try (PreparedStatement ps = con.prepareStatement("DELETE FROM reserva WHERE referencia = ?")) { ps.setString(1, id); ps.executeUpdate(); }
                try (PreparedStatement ps = con.prepareStatement("UPDATE plazas SET libres = libres + ? WHERE fecha = ?")) {
                    ps.setInt(1, personas); ps.setObject(2, fecha); ps.executeUpdate();
                }
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw new PersistenciaException("anular " + id, e);
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("abrir la conexión para anular", e);
        }
    }

    @Override
    public int plazasLibres(LocalDate dia) {
        try (Connection con = ds.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT libres FROM plazas WHERE fecha = ?")) {
            ps.setObject(1, dia);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : CargaInicial.AFORO_POR_DIA; }
        } catch (SQLException e) {
            throw new PersistenciaException("leer las plazas del " + dia, e);
        }
    }

    private static int plazasLibresBloqueando(Connection con, LocalDate dia) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("SELECT libres FROM plazas WHERE fecha = ? FOR UPDATE")) {
            ps.setObject(1, dia);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return rs.getInt(1); }
        }
        try (PreparedStatement ps = con.prepareStatement("INSERT INTO plazas (fecha, libres) VALUES (?, ?)")) {
            ps.setObject(1, dia); ps.setInt(2, CargaInicial.AFORO_POR_DIA); ps.executeUpdate();
        }
        return CargaInicial.AFORO_POR_DIA;
    }
}

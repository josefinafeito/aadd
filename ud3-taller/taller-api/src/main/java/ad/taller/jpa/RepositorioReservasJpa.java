package ad.taller.jpa;

import ad.taller.dominio.ReferenciaRepetidaException;
import ad.taller.dominio.Repositorio;
import ad.taller.dominio.Reserva;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * El mismo Repositorio de siempre, cumplido con JPA. Compáralo con RepositorioReservasJdbc:
 * no hay SQL, no hay ResultSet, no hay try-with-resources. Todo eso lo hace Hibernate, y a
 * cambio hay que saber qué consultas genera (T6) y cuándo abre y cierra la sesión (T4).
 */
@Component
@Profile("jpa")
@Transactional(readOnly = true)
public class RepositorioReservasJpa implements Repositorio<Reserva> {

    private final ReservaJpa reservas;
    private final ClienteJpa clientes;

    public RepositorioReservasJpa(ReservaJpa reservas, ClienteJpa clientes) {
        this.reservas = reservas; this.clientes = clientes;
    }

    @Override
    public List<Reserva> cargarTodos() {
        return reservas.todasConCliente().stream().map(ReservaEntidad::aDominio).toList();
    }

    @Override
    public Optional<Reserva> buscar(String id) {
        return reservas.findByReferencia(id).map(ReservaEntidad::aDominio);
    }

    @Override
    public List<Reserva> deFecha(LocalDate dia) {
        return reservas.deFechaConCliente(dia).stream().map(ReservaEntidad::aDominio).toList();
    }

    /** ACTIVIDAD 5 · Las reservas grandes. No está en la interfaz: es una pregunta del taller, solo con JPA. */
    public List<Reserva> dePersonas(int minimo) {
        return reservas.findByPersonasGreaterThanEqualOrderByReferencia(minimo).stream()
                .map(ReservaEntidad::aDominio)       // aDominio() pide el nombre del cliente: ahí salta cada consulta de más
                .toList();
    }

    @Override
    @Transactional
    public void guardar(Reserva r) {
        ClienteEntidad cliente = clientes.findByNombre(r.cliente()).orElseGet(() -> clientes.save(new ClienteEntidad(r.cliente())));
        try {
            reservas.saveAndFlush(new ReservaEntidad(r.id(), cliente, r.fecha(), r.personas()));
        } catch (DataIntegrityViolationException e) {
            throw new ReferenciaRepetidaException(r.id());
        }
    }

    @Override
    @Transactional
    public boolean eliminar(String id) {
        return reservas.findByReferencia(id).map(e -> { reservas.delete(e); return true; }).orElse(false);
    }
}

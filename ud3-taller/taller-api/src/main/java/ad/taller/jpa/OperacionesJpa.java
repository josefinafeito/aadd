package ad.taller.jpa;

import ad.taller.dominio.*;
import ad.taller.jdbc.CargaInicial;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Reservar y anular con transacciones declarativas (T9): @Transactional abre la transacción al
 * entrar en el método y hace commit al salir; si sale por una excepción, rollback. No hay
 * setAutoCommit, ni commit, ni rollback escritos: compáralo con OperacionesJdbc, que hace lo mismo.
 *
 * Las excepciones de negocio (SinPlazasException) salen del método y provocan el rollback igual:
 * son RuntimeException, que es lo que @Transactional entiende como «deshaz».
 */
@Service
@Profile("jpa")
public class OperacionesJpa implements OperacionesReserva {

    private final ReservaJpa reservas;
    private final ClienteJpa clientes;
    private final PlazasJpa plazas;

    public OperacionesJpa(ReservaJpa reservas, ClienteJpa clientes, PlazasJpa plazas) {
        this.reservas = reservas; this.clientes = clientes; this.plazas = plazas;
    }

    @Override
    @Transactional
    public Reserva reservar(Reserva r) {
        PlazasEntidad dia = plazas.findByFecha(r.fecha())                       // bloquea la fila
                .orElseGet(() -> plazas.save(new PlazasEntidad(r.fecha(), CargaInicial.AFORO_POR_DIA)));
        if (dia.getLibres() < r.personas()) throw new SinPlazasException(r.fecha(), dia.getLibres(), r.personas());
        dia.restar(r.personas());                                                // Hibernate hará el UPDATE al salir
        ClienteEntidad cliente = clientes.findByNombre(r.cliente()).orElseGet(() -> clientes.save(new ClienteEntidad(r.cliente())));
        try {
            reservas.saveAndFlush(new ReservaEntidad(r.id(), cliente, r.fecha(), r.personas()));
        } catch (DataIntegrityViolationException e) {
            throw new ReferenciaRepetidaException(r.id());                      // y rollback de las plazas
        }
        return r;
    }

    @Override
    @Transactional
    public boolean anular(String id) {
        return reservas.findByReferencia(id).map(e -> {
            plazas.findByFecha(e.getFecha()).ifPresent(dia -> dia.sumar(e.getPersonas()));
            reservas.delete(e);
            return true;
        }).orElse(false);
    }

    @Override
    @Transactional(readOnly = true)
    public int plazasLibres(LocalDate dia) {
        return plazas.findById(dia).map(PlazasEntidad::getLibres).orElse(CargaInicial.AFORO_POR_DIA);
    }
}

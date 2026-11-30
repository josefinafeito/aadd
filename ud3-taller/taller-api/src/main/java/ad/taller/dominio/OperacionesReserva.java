package ad.taller.dominio;

/**
 * Las dos operaciones de negocio que tocan dos tablas a la vez y tienen que ser todo o nada.
 * En el perfil jdbc las hace la transacción a mano de la UD2; en el perfil jpa, @Transactional.
 */
public interface OperacionesReserva {
    /** Descuenta las plazas del día e inserta la reserva. Lanza SinPlazasException si no caben. */
    Reserva reservar(Reserva r);
    /** Borra la reserva y devuelve sus plazas. false si no existía. */
    boolean anular(String id);
    /** Plazas libres de un día; el aforo completo si no hay reservas ese día. */
    int plazasLibres(java.time.LocalDate dia);
}

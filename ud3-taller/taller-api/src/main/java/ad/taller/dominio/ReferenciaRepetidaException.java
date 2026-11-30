package ad.taller.dominio;

/** Ya hay una reserva con esa referencia. La API lo convierte en un 409. */
public class ReferenciaRepetidaException extends RuntimeException {
    public ReferenciaRepetidaException(String id) { super("Ya existe la reserva " + id); }
}

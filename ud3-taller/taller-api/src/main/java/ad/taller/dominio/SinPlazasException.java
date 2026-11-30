package ad.taller.dominio;

/** No caben las personas pedidas ese día. La API lo convierte en un 409. */
public class SinPlazasException extends RuntimeException {
    public SinPlazasException(java.time.LocalDate dia, int libres, int pedidas) {
        super("El " + dia + " quedan " + libres + " plazas y se piden " + pedidas);
    }
}

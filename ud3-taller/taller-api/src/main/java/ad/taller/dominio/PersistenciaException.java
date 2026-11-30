package ad.taller.dominio;

/** Un fallo de la capa de datos, con la operación en el mensaje. No comprobada, como en la UD2. */
public class PersistenciaException extends RuntimeException {
    public PersistenciaException(String operacion, Throwable causa) {
        super("No se pudo " + operacion + ": " + causa.getMessage(), causa);
    }
    public PersistenciaException(String mensaje) { super(mensaje); }
}

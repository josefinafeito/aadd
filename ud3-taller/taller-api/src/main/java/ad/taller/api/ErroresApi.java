package ad.taller.api;

import ad.taller.dominio.PersistenciaException;
import ad.taller.dominio.ReferenciaRepetidaException;
import ad.taller.dominio.SinPlazasException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Qué responde la API cuando algo falla. Sin esto, cualquier excepción sería un 500 con una traza
 * de Java que el cliente no entiende. Aquí cada fallo tiene su código y un mensaje que se puede
 * enseñar en pantalla: es parte del contrato de la API (T14).
 */
@RestControllerAdvice
public class ErroresApi {

    /** 400: el JSON no cumple las reglas de ReservaPeticion. Se devuelve campo a campo. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> noValida(MethodArgumentNotValidException e) {
        Map<String, String> campos = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> campos.put(f.getField(), f.getDefaultMessage()));
        return ResponseEntity.badRequest().body(Map.of("error", "datos no válidos", "campos", campos));
    }

    /** 409: la petición es válida pero el estado de la base no la admite. */
    @ExceptionHandler({SinPlazasException.class, ReferenciaRepetidaException.class})
    public ResponseEntity<Map<String, Object>> conflicto(RuntimeException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
    }

    /** 500: la base no responde o algo se rompió. El detalle va al registro, no al cliente. */
    @ExceptionHandler(PersistenciaException.class)
    public ResponseEntity<Map<String, Object>> persistencia(PersistenciaException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "fallo en la capa de datos"));
    }
}

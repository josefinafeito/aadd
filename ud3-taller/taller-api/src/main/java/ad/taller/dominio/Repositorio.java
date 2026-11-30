package ad.taller.dominio;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * La misma frontera de la UD1 y la UD2, con la consulta por día de la actividad 2 de la UD2.
 * El controlador de la API solo conoce esta interfaz: le da igual si detrás hay JDBC o JPA.
 */
public interface Repositorio<T> {
    List<T> cargarTodos();
    Optional<T> buscar(String id);
    List<T> deFecha(LocalDate dia);
    void guardar(T elemento);
    boolean eliminar(String id);
}

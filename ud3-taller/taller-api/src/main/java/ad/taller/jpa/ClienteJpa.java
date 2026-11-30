package ad.taller.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Spring Data escribe la implementación: findByNombre se convierte en SELECT … WHERE nombre = ?
 * solo por cómo se llama el método (consulta derivada, T7). No hay ninguna clase que lo implemente.
 */
public interface ClienteJpa extends JpaRepository<ClienteEntidad, Long> {
    Optional<ClienteEntidad> findByNombre(String nombre);
}

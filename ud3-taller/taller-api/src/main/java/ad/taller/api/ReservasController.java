package ad.taller.api;

import ad.taller.dominio.OperacionesReserva;
import ad.taller.dominio.Repositorio;
import ad.taller.dominio.Reserva;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * La API del taller. Cada método es una ruta: Spring lo llama cuando llega una petición que
 * encaja con la anotación. Devuelve objetos; Jackson los convierte en JSON. Recibe objetos;
 * Jackson los construye desde el JSON y, con @Valid, los comprueba antes.
 *
 * El controlador no sabe si detrás hay JDBC o JPA: solo conoce las dos interfaces del dominio.
 * Por eso la API es idéntica con los dos perfiles, y las mismas pruebas pasan con los dos.
 *
 *   GET    /api/reservas              todas (o ?fecha=2026-11-05, las de un día)
 *   GET    /api/reservas/R042         una, o 404
 *   POST   /api/reservas              crear (reservar plazas): 201, 400 si no valida, 409 si no caben o la referencia existe
 *   DELETE /api/reservas/R042         anular: 204, o 404
 *   GET    /api/plazas/2026-11-05     plazas libres ese día
 */
@RestController
@RequestMapping("/api")
public class ReservasController {

    private final Repositorio<Reserva> repositorio;
    private final OperacionesReserva operaciones;

    public ReservasController(Repositorio<Reserva> repositorio, OperacionesReserva operaciones) {
        this.repositorio = repositorio; this.operaciones = operaciones;
    }

    @GetMapping("/reservas")
    public List<Reserva> listar(@RequestParam(required = false) LocalDate fecha) {
        return fecha == null ? repositorio.cargarTodos() : repositorio.deFecha(fecha);
    }

    @GetMapping("/reservas/{id}")
    public ResponseEntity<Reserva> una(@PathVariable String id) {
        return repositorio.buscar(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/reservas")
    public ResponseEntity<Reserva> crear(@Valid @RequestBody ReservaPeticion peticion) {
        Reserva creada = operaciones.reservar(peticion.aDominio());
        return ResponseEntity.created(URI.create("/api/reservas/" + creada.id())).body(creada);
    }

    @DeleteMapping("/reservas/{id}")
    public ResponseEntity<Void> anular(@PathVariable String id) {
        return operaciones.anular(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @GetMapping("/plazas/{fecha}")
    public Map<String, Object> plazas(@PathVariable LocalDate fecha) {
        return Map.of("fecha", fecha, "libres", operaciones.plazasLibres(fecha));
    }
}

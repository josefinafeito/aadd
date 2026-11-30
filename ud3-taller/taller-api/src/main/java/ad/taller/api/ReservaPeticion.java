package ad.taller.api;

import ad.taller.dominio.Reserva;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

/**
 * Lo que la API ACEPTA al crear una reserva. Es un DTO: un objeto hecho para el transporte, con
 * sus reglas de validación. No es la entidad ni el record del dominio: lo que entra por HTTP se
 * comprueba antes de convertirlo en una Reserva. Si una regla falla, Spring responde 400 solo.
 */
public record ReservaPeticion(
        @NotBlank @Pattern(regexp = "R\\d{3}", message = "la referencia es R y tres cifras") String id,
        @NotBlank @Size(max = 80) String cliente,
        @NotNull @FutureOrPresent(message = "la fecha no puede ser pasada") LocalDate fecha,
        @Min(1) @Max(30) int personas) {

    public Reserva aDominio() { return new Reserva(id, cliente, fecha, personas); }
}

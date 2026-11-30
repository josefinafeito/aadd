package ad.taller.dominio;

import java.time.LocalDate;

/**
 * La reserva, igual que en la UD1 y la UD2. Es lo que la API devuelve y lo que recibe.
 * No sabe nada de tablas, de JSON ni de HTTP: por eso puede ser la misma en las tres unidades.
 */
public record Reserva(String id, String cliente, LocalDate fecha, int personas) { }

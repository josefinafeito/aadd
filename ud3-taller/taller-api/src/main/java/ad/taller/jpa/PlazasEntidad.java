package ad.taller.jpa;

import jakarta.persistence.*;

import java.time.LocalDate;

/** La tabla plazas: la clave es la fecha, no un número. */
@Entity
@Table(name = "plazas")
public class PlazasEntidad {

    @Id
    private LocalDate fecha;

    @Column(nullable = false)
    private int libres;

    protected PlazasEntidad() { }
    public PlazasEntidad(LocalDate fecha, int libres) { this.fecha = fecha; this.libres = libres; }

    public LocalDate getFecha() { return fecha; }
    public int getLibres() { return libres; }
    public void restar(int n) { libres -= n; }
    public void sumar(int n) { libres += n; }
}

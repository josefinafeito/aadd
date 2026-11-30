package ad.taller.jpa;

import ad.taller.dominio.Reserva;
import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * La tabla reserva, vista como clase. Lo nuevo respecto a la UD2 es @ManyToOne: la columna
 * cliente_id deja de ser un número y pasa a ser UN OBJETO ClienteEntidad. Hibernate hace el JOIN
 * por nosotros… o hace una consulta por cada reserva si no se lo pedimos bien (el N+1, T6).
 *
 * fetch = LAZY: el cliente no se carga hasta que alguien llama a getCliente(). Es la opción
 * correcta por defecto, y es la que obliga a pensar en el JOIN FETCH de ReservaJpa.
 */
@Entity
@Table(name = "reserva")
public class ReservaEntidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 4)
    private String referencia;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id")
    private ClienteEntidad cliente;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(nullable = false)
    private int personas;

    protected ReservaEntidad() { }
    public ReservaEntidad(String referencia, ClienteEntidad cliente, LocalDate fecha, int personas) {
        this.referencia = referencia; this.cliente = cliente; this.fecha = fecha; this.personas = personas;
    }

    /** De la entidad al record del dominio: lo que ve el resto del programa y la API. */
    public Reserva aDominio() {
        return new Reserva(referencia.trim(), cliente.getNombre(), fecha, personas);
    }

    public String getReferencia() { return referencia; }
    public ClienteEntidad getCliente() { return cliente; }
    public LocalDate getFecha() { return fecha; }
    public int getPersonas() { return personas; }
}

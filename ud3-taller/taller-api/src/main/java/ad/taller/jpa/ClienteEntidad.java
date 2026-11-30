package ad.taller.jpa;

import jakarta.persistence.*;

/**
 * La tabla cliente, vista como clase. Cada anotación le dice a Hibernate una cosa que en la UD2
 * escribíamos en SQL: @Entity «esto es una tabla», @Table cuál, @Id la clave, @GeneratedValue
 * que la pone la base (el BIGSERIAL de V1), @Column cómo se llama la columna.
 */
@Entity
@Table(name = "cliente")
public class ClienteEntidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String nombre;

    protected ClienteEntidad() { }              // Hibernate necesita un constructor vacío
    public ClienteEntidad(String nombre) { this.nombre = nombre; }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
}

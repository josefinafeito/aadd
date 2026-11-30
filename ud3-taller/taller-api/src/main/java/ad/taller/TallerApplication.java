package ad.taller;

import ad.taller.dominio.Repositorio;
import ad.taller.dominio.Reserva;
import ad.taller.jdbc.CargaInicial;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import javax.sql.DataSource;
import java.nio.file.Path;

/**
 * El taller de reservas, paso 3: el mismo repositorio de la UD2, detrás de una API.
 *
 * Arrancar:  docker compose up -d  y  mvn spring-boot:run        → http://localhost:8080/api/reservas
 * Contrato:  http://localhost:8080/swagger-ui.html
 * Probar:    mvn test   (H2 en memoria; las mismas pruebas pasan con el perfil jpa y con el jdbc)
 *
 * Lo que hace Spring Boot aquí, y antes hacíamos a mano: crea el pool (DataSource) con lo que diga
 * application.yml, ejecuta Flyway al arrancar, levanta Tomcat en el 8080 y construye cada clase
 * anotada con @Service, @Repository o @RestController pasándole por el constructor lo que necesite.
 * Eso último se llama inyección de dependencias: nadie hace «new» de nada.
 */
@SpringBootApplication
public class TallerApplication {

    public static void main(String[] args) {
        SpringApplication.run(TallerApplication.class, args);
    }

    /** Si la tabla está vacía, se cargan las 180 reservas de la UD1. Igual que hacía Main en la UD2. */
    @Bean
    CommandLineRunner datosIniciales(DataSource ds, Repositorio<Reserva> repositorio,
                                     @org.springframework.beans.factory.annotation.Value("${taller.datos-iniciales}") String fichero) {
        return args -> {
            if (repositorio.cargarTodos().isEmpty()) {
                int n = CargaInicial.cargar(ds, CargaInicial.leerJson(Path.of(fichero)));
                System.out.println("Cargadas " + n + " reservas iniciales.");
            }
        };
    }
}

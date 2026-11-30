package ad.taller.api;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Permite que la web de React (que corre en otro puerto, el 5173 de Vite) llame a esta API.
 * Sin esto el navegador bloquea la llamada: es la protección de origen cruzado (CORS).
 * En producción se pondría el dominio real, no «cualquiera».
 */
@Configuration
public class Cors implements WebMvcConfigurer {
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**").allowedOrigins("http://localhost:5173").allowedMethods("GET", "POST", "DELETE");
    }
}

package cl.kioskonube.pagos.config;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Parámetros de la regla antifraude (application.yml: kioskonube.antifraude). */
@Validated
@ConfigurationProperties(prefix = "kioskonube.antifraude")
public record AntifraudeProperties(@Min(1) int maxIntentos, @Min(1) int ventanaSegundos) {
}

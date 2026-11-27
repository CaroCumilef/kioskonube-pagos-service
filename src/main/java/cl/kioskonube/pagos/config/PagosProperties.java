package cl.kioskonube.pagos.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Nombres de tópicos Kafka y exchanges RabbitMQ (application.yml: kioskonube.*). */
@Validated
@ConfigurationProperties(prefix = "kioskonube")
public record PagosProperties(@NotNull @Valid Kafka kafka, @NotNull @Valid Mensajeria mensajeria) {

    public record Kafka(@NotNull @Valid Topicos topicos) {
    }

    public record Topicos(@NotBlank String pagos) {
    }

    public record Mensajeria(@NotNull @Valid Publicacion notificaciones) {
    }

    public record Publicacion(@NotBlank String exchange, @NotBlank String routingKey) {
    }
}

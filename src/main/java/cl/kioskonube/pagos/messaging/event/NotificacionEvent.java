package cl.kioskonube.pagos.messaging.event;

import java.time.Instant;

/** Mensaje RabbitMQ que consume notificaciones-service para enviar el correo. */
public record NotificacionEvent(String id, String destinatario, String asunto, String mensaje,
                                String origen, Instant fechaCreacion) {
}

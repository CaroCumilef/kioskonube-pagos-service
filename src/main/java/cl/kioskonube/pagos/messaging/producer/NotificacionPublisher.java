package cl.kioskonube.pagos.messaging.producer;

import cl.kioskonube.pagos.config.PagosProperties;
import cl.kioskonube.pagos.messaging.event.NotificacionEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

/** Productor RabbitMQ (punto a punto) hacia notificaciones-service. No es crítico para el pago. */
@Component
public class NotificacionPublisher {

    private static final Logger log = LoggerFactory.getLogger(NotificacionPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final PagosProperties props;

    public NotificacionPublisher(RabbitTemplate rabbitTemplate, PagosProperties props) {
        this.rabbitTemplate = rabbitTemplate;
        this.props = props;
    }

    public void notificar(String destinatario, String asunto, String mensaje) {
        try {
            NotificacionEvent evento = new NotificacionEvent(UUID.randomUUID().toString(), destinatario, asunto,
                    mensaje, "pagos-service", Instant.now());
            rabbitTemplate.convertAndSend(props.mensajeria().notificaciones().exchange(),
                    props.mensajeria().notificaciones().routingKey(), evento);
        } catch (AmqpException e) {
            log.warn("[rabbitmq] No se pudo solicitar la notificación a {}: {}", destinatario, e.getMessage());
        }
    }
}

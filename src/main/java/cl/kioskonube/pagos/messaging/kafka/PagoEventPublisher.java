package cl.kioskonube.pagos.messaging.kafka;

import cl.kioskonube.pagos.config.PagosProperties;
import cl.kioskonube.pagos.messaging.event.EventoPago;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/** Productor Kafka del tópico kioskonube.pagos. */
@Component
public class PagoEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(PagoEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topico;

    public PagoEventPublisher(KafkaTemplate<String, Object> kafkaTemplate, PagosProperties props) {
        this.kafkaTemplate = kafkaTemplate;
        this.topico = props.kafka().topicos().pagos();
    }

    /** @param clave hash de la tarjeta (todos los intentos de una tarjeta en la misma partición) */
    public void publicar(String clave, EventoPago evento) {
        try {
            kafkaTemplate.send(topico, clave, evento).whenComplete((resultado, error) -> {
                if (error != null) {
                    log.error("[kafka] No se pudo publicar {} pagoId={}: {}", evento.tipo(), evento.pagoId(), error.getMessage());
                } else {
                    log.info("[kafka] {} publicado topico={} particion={} offset={} orden={}",
                            evento.tipo(), topico, resultado.getRecordMetadata().partition(),
                            resultado.getRecordMetadata().offset(), evento.ordenId());
                }
            });
        } catch (Exception e) {
            log.error("[kafka] Error al enviar {} pagoId={}: {}", evento.tipo(), evento.pagoId(), e.getMessage());
        }
    }
}

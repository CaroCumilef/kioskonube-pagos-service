package cl.kioskonube.pagos.service;

import cl.kioskonube.pagos.domain.AlertaFraude;
import cl.kioskonube.pagos.domain.EstadoPago;
import cl.kioskonube.pagos.domain.Pago;
import cl.kioskonube.pagos.dto.AlertaResponse;
import cl.kioskonube.pagos.dto.PagoRequest;
import cl.kioskonube.pagos.dto.PagoResponse;
import cl.kioskonube.pagos.messaging.event.EventoPago;
import cl.kioskonube.pagos.messaging.event.TipoEventoPago;
import cl.kioskonube.pagos.messaging.kafka.PagoEventPublisher;
import cl.kioskonube.pagos.messaging.producer.NotificacionPublisher;
import cl.kioskonube.pagos.repository.AlertaFraudeRepository;
import cl.kioskonube.pagos.repository.PagoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Procesa pagos simulados con control antifraude.
 * No conoce Kafka ni RabbitMQ directamente: usa PagoEventPublisher y NotificacionPublisher.
 */
@Service
public class PagoService {

    private static final Logger log = LoggerFactory.getLogger(PagoService.class);

    private final PagoRepository pagos;
    private final AlertaFraudeRepository alertas;
    private final ReglaAntifraude regla;
    private final PagoEventPublisher kafka;
    private final NotificacionPublisher notificaciones;

    public PagoService(PagoRepository pagos, AlertaFraudeRepository alertas, ReglaAntifraude regla,
                       PagoEventPublisher kafka, NotificacionPublisher notificaciones) {
        this.pagos = pagos;
        this.alertas = alertas;
        this.regla = regla;
        this.kafka = kafka;
        this.notificaciones = notificaciones;
    }

    @Transactional
    public PagoResponse procesar(PagoRequest req, String usuarioId) {
        Instant ahora = Instant.now();
        String hash = sha256(req.numeroTarjeta());
        String ultimos4 = req.numeroTarjeta().substring(req.numeroTarjeta().length() - 4);
        String email = req.clienteEmail().trim().toLowerCase();

        ReglaAntifraude.Resultado control = regla.evaluar(hash, ahora);

        if (control.bloqueado()) {
            String motivo = "Bloqueo preventivo: la tarjeta se usó " + control.intentosEnVentana()
                    + " veces en " + regla.getVentanaSegundos() + " segundos";
            Pago pago = pagos.save(new Pago(req.ordenId(), usuarioId, email, req.monto(), ultimos4, hash,
                    EstadoPago.RECHAZADO_FRAUDE, motivo, null, ahora));
            alertas.save(new AlertaFraude(pago.getId(), req.ordenId(), usuarioId, ultimos4,
                    control.intentosEnVentana(), regla.getVentanaSegundos(), ahora));
            log.warn("[antifraude] ALERTA tarjeta=****{} intentos={} en {}s orden={} usuario={}",
                    ultimos4, control.intentosEnVentana(), regla.getVentanaSegundos(), req.ordenId(), usuarioId);
            kafka.publicar(hash, evento(TipoEventoPago.ALERTA_FRAUDE, pago, control.intentosEnVentana()));
            notificaciones.notificar(email, "Alerta de seguridad en tu tarjeta ****" + ultimos4,
                    "Bloqueamos un intento de pago por la orden #" + req.ordenId() + ". " + motivo + ".");
            return PagoResponse.desde(pago);
        }

        // Pago simulado: una tarjeta terminada en 0000 simula un rechazo del emisor
        boolean aprobado = !ultimos4.equals("0000");
        EstadoPago estado = aprobado ? EstadoPago.APROBADO : EstadoPago.RECHAZADO;
        String motivo = aprobado ? "Pago autorizado" : "Rechazado por el emisor (simulación)";
        String codigo = aprobado ? String.valueOf(ThreadLocalRandom.current().nextInt(100000, 999999)) : null;

        Pago pago = pagos.save(new Pago(req.ordenId(), usuarioId, email, req.monto(), ultimos4, hash,
                estado, motivo, codigo, ahora));
        log.info("[pago] orden={} estado={} monto={} tarjeta=****{} intentosEnVentana={}",
                req.ordenId(), estado, req.monto(), ultimos4, control.intentosEnVentana());
        kafka.publicar(hash, evento(aprobado ? TipoEventoPago.PAGO_APROBADO : TipoEventoPago.PAGO_RECHAZADO,
                pago, control.intentosEnVentana()));
        if (aprobado) {
            notificaciones.notificar(email, "Pago aprobado - orden #" + req.ordenId(),
                    "Recibimos tu pago de $" + req.monto() + " con la tarjeta ****" + ultimos4
                            + ". Código de autorización: " + codigo + ".");
        }
        return PagoResponse.desde(pago);
    }

    @Transactional(readOnly = true)
    public List<PagoResponse> listar(Long ordenId, String usuarioId) {
        List<Pago> lista = ordenId != null ? pagos.findByOrdenIdOrderByIdDesc(ordenId) : pagos.findByUsuarioIdOrderByIdDesc(usuarioId);
        return lista.stream().map(PagoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public List<AlertaResponse> alertas() {
        return alertas.findTop50ByOrderByIdDesc().stream().map(AlertaResponse::desde).toList();
    }

    private EventoPago evento(TipoEventoPago tipo, Pago p, int intentos) {
        return new EventoPago(UUID.randomUUID().toString(), "1", tipo, p.getId(), p.getOrdenId(), p.getUsuarioId(),
                p.getMonto(), p.getTarjetaUltimos4(), intentos, p.getMotivo(), p.getFecha());
    }

    private static String sha256(String valor) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(valor.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }
}

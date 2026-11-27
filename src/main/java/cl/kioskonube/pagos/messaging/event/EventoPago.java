package cl.kioskonube.pagos.messaging.event;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Evento del tópico kioskonube.pagos.
 *
 * eventoId           UUID único (idempotencia en los consumidores).
 * version            versión del contrato.
 * tipo               PAGO_APROBADO, PAGO_RECHAZADO o ALERTA_FRAUDE.
 * pagoId, ordenId    para relacionar el evento con la orden y el registro del pago.
 * usuarioId          "sub" del JWT de quien pagó.
 * monto              para métricas de ventas en tiempo real.
 * tarjetaUltimos4    identifica la tarjeta en el dashboard SIN exponer el número completo.
 * intentosEnVentana  cuántas veces se usó la tarjeta en la ventana (explica la alerta).
 * motivo             texto del rechazo o de la alerta.
 * fecha              cuándo ocurrió.
 * La KEY del mensaje es el hash de la tarjeta: los intentos de una misma tarjeta quedan en la misma
 * partición, en orden, y un consumidor puede analizarlos juntos.
 */
public record EventoPago(
        String eventoId,
        String version,
        TipoEventoPago tipo,
        Long pagoId,
        Long ordenId,
        String usuarioId,
        BigDecimal monto,
        String tarjetaUltimos4,
        int intentosEnVentana,
        String motivo,
        Instant fecha
) {
}

package cl.kioskonube.pagos.dto;

import cl.kioskonube.pagos.domain.EstadoPago;
import cl.kioskonube.pagos.domain.Pago;

import java.math.BigDecimal;
import java.time.Instant;

public record PagoResponse(Long id, Long ordenId, BigDecimal monto, String tarjeta, EstadoPago estado,
                           String motivo, String codigoAutorizacion, Instant fecha) {

    public static PagoResponse desde(Pago p) {
        return new PagoResponse(p.getId(), p.getOrdenId(), p.getMonto(), "**** " + p.getTarjetaUltimos4(),
                p.getEstado(), p.getMotivo(), p.getCodigoAutorizacion(), p.getFecha());
    }
}

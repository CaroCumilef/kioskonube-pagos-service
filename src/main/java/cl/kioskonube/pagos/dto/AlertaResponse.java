package cl.kioskonube.pagos.dto;

import cl.kioskonube.pagos.domain.AlertaFraude;

import java.time.Instant;

public record AlertaResponse(Long id, Long pagoId, Long ordenId, String usuarioId, String tarjeta,
                             int intentosEnVentana, int ventanaSegundos, Instant fecha) {

    public static AlertaResponse desde(AlertaFraude a) {
        return new AlertaResponse(a.getId(), a.getPagoId(), a.getOrdenId(), a.getUsuarioId(),
                "**** " + a.getTarjetaUltimos4(), a.getIntentosEnVentana(), a.getVentanaSegundos(), a.getFecha());
    }
}

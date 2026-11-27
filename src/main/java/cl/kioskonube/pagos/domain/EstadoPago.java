package cl.kioskonube.pagos.domain;

public enum EstadoPago {
    APROBADO,
    RECHAZADO,          // rechazo simulado del emisor (tarjeta terminada en 0000)
    RECHAZADO_FRAUDE    // bloqueado por la regla antifraude
}

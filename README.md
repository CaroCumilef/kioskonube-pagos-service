# kioskonube-pagos-service (puerto 8087)

Pagos simulados con regla antifraude: si la misma tarjeta se usa **más de 3 veces en 10 segundos**
el intento se bloquea (HTTP 429), se registra en `alertas_fraude` y se publica `ALERTA_FRAUDE` en Kafka.

- Kafka: publica PAGO_APROBADO / PAGO_RECHAZADO / ALERTA_FRAUDE en `kioskonube.pagos` (key = hash de la tarjeta).
- RabbitMQ: pide el correo a notificaciones-service (exchange direct `notificaciones.exchange`).
- Nunca guarda el número completo de la tarjeta (solo hash SHA-256 y últimos 4 dígitos).
- Tarjeta terminada en `0000` simula un rechazo del emisor (HTTP 402).

| Método | Ruta | Descripción |
|---|---|---|
| POST | /pagos | Pagar una orden (`ordenId`, `monto`, `numeroTarjeta`, `titular`, `clienteEmail`) |
| GET | /pagos?ordenId= | Pagos de una orden (o del usuario) |
| GET | /pagos/alertas | Alertas de fraude (ADMIN) |

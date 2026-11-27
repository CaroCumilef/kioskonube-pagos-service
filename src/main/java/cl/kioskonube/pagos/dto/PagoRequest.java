package cl.kioskonube.pagos.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** Solicitud de pago simulado. El número de tarjeta solo se usa en memoria (se guarda hash + últimos 4). */
public record PagoRequest(
        @NotNull(message = "El ordenId es obligatorio")
        @Positive(message = "El ordenId debe ser positivo")
        Long ordenId,

        @NotNull(message = "El monto es obligatorio")
        @DecimalMin(value = "1", message = "El monto debe ser mayor a 0")
        BigDecimal monto,

        @NotBlank(message = "El número de tarjeta es obligatorio")
        @Pattern(regexp = "^\\d{13,19}$", message = "El número de tarjeta debe tener entre 13 y 19 dígitos")
        String numeroTarjeta,

        @NotBlank(message = "El titular es obligatorio")
        @Size(max = 100, message = "El titular no puede superar 100 caracteres")
        String titular,

        @NotBlank(message = "El email es obligatorio")
        @Email(message = "El email no es válido")
        String clienteEmail
) {
}

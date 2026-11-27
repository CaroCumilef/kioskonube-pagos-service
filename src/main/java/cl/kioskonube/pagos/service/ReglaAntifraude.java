package cl.kioskonube.pagos.service;

import cl.kioskonube.pagos.config.AntifraudeProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Regla antifraude con ventana deslizante en memoria:
 * si una misma tarjeta se usa MÁS de maxIntentos veces dentro de ventanaSegundos, el intento se bloquea.
 * Cuenta todos los intentos (aprobados, rechazados y bloqueados).
 */
@Component
public class ReglaAntifraude {

    public record Resultado(boolean bloqueado, int intentosEnVentana) {
    }

    private final int maxIntentos;
    private final Duration ventana;
    private final Map<String, Deque<Instant>> intentosPorTarjeta = new ConcurrentHashMap<>();

    public ReglaAntifraude(AntifraudeProperties props) {
        this.maxIntentos = props.maxIntentos();
        this.ventana = Duration.ofSeconds(props.ventanaSegundos());
    }

    public Resultado evaluar(String tarjetaHash, Instant ahora) {
        Deque<Instant> intentos = intentosPorTarjeta.computeIfAbsent(tarjetaHash, k -> new ArrayDeque<>());
        synchronized (intentos) {
            Instant limite = ahora.minus(ventana);
            while (!intentos.isEmpty() && intentos.peekFirst().isBefore(limite)) {
                intentos.pollFirst();
            }
            intentos.addLast(ahora);
            int total = intentos.size();
            return new Resultado(total > maxIntentos, total);
        }
    }

    public int getMaxIntentos() {
        return maxIntentos;
    }

    public int getVentanaSegundos() {
        return (int) ventana.toSeconds();
    }
}

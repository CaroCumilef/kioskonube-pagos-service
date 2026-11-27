package cl.kioskonube.pagos;

import cl.kioskonube.pagos.config.AntifraudeProperties;
import cl.kioskonube.pagos.service.ReglaAntifraude;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Prueba unitaria de la regla: más de 3 usos de la misma tarjeta en 10 segundos = bloqueo. */
class ReglaAntifraudeTest {

    private final ReglaAntifraude regla = new ReglaAntifraude(new AntifraudeProperties(3, 10));

    @Test
    void bloqueaElCuartoIntentoDentroDeLaVentana() {
        Instant t = Instant.parse("2026-11-27T12:00:00Z");
        assertFalse(regla.evaluar("tarjeta-a", t).bloqueado());
        assertFalse(regla.evaluar("tarjeta-a", t.plusSeconds(1)).bloqueado());
        assertFalse(regla.evaluar("tarjeta-a", t.plusSeconds(2)).bloqueado());
        ReglaAntifraude.Resultado cuarto = regla.evaluar("tarjeta-a", t.plusSeconds(3));
        assertTrue(cuarto.bloqueado());
        assertEquals(4, cuarto.intentosEnVentana());
    }

    @Test
    void noBloqueaSiLosIntentosEstanFueraDeLaVentana() {
        Instant t = Instant.parse("2026-11-27T12:00:00Z");
        regla.evaluar("tarjeta-b", t);
        regla.evaluar("tarjeta-b", t.plusSeconds(1));
        regla.evaluar("tarjeta-b", t.plusSeconds(2));
        assertFalse(regla.evaluar("tarjeta-b", t.plusSeconds(15)).bloqueado());
    }

    @Test
    void cadaTarjetaTieneSuPropiaVentana() {
        Instant t = Instant.parse("2026-11-27T12:00:00Z");
        for (int i = 0; i < 3; i++) {
            regla.evaluar("tarjeta-c", t);
        }
        assertFalse(regla.evaluar("tarjeta-d", t).bloqueado());
    }
}

package cl.kioskonube.pagos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/** Registro de cada bloqueo preventivo de la regla antifraude. */
@Entity
@Table(name = "alertas_fraude")
public class AlertaFraude {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pago_id")
    private Long pagoId;

    @Column(name = "orden_id", nullable = false)
    private Long ordenId;

    @Column(name = "usuario_id", nullable = false, length = 100)
    private String usuarioId;

    @Column(name = "tarjeta_ultimos4", nullable = false, length = 4)
    private String tarjetaUltimos4;

    @Column(name = "intentos_en_ventana", nullable = false)
    private int intentosEnVentana;

    @Column(name = "ventana_segundos", nullable = false)
    private int ventanaSegundos;

    @Column(nullable = false)
    private Instant fecha;

    protected AlertaFraude() {
    }

    public AlertaFraude(Long pagoId, Long ordenId, String usuarioId, String tarjetaUltimos4,
                        int intentosEnVentana, int ventanaSegundos, Instant fecha) {
        this.pagoId = pagoId;
        this.ordenId = ordenId;
        this.usuarioId = usuarioId;
        this.tarjetaUltimos4 = tarjetaUltimos4;
        this.intentosEnVentana = intentosEnVentana;
        this.ventanaSegundos = ventanaSegundos;
        this.fecha = fecha;
    }

    public Long getId() { return id; }
    public Long getPagoId() { return pagoId; }
    public Long getOrdenId() { return ordenId; }
    public String getUsuarioId() { return usuarioId; }
    public String getTarjetaUltimos4() { return tarjetaUltimos4; }
    public int getIntentosEnVentana() { return intentosEnVentana; }
    public int getVentanaSegundos() { return ventanaSegundos; }
    public Instant getFecha() { return fecha; }
}

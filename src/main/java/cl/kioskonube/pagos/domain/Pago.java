package cl.kioskonube.pagos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Intento de pago. Por seguridad NUNCA se guarda el número completo de la tarjeta:
 * solo sus últimos 4 dígitos y un hash SHA-256 para la regla antifraude.
 */
@Entity
@Table(name = "pagos", indexes = @Index(name = "idx_pagos_tarjeta_fecha", columnList = "tarjeta_hash, fecha"))
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "orden_id", nullable = false)
    private Long ordenId;

    @Column(name = "usuario_id", nullable = false, length = 100)
    private String usuarioId;

    @Column(name = "cliente_email", nullable = false, length = 150)
    private String clienteEmail;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal monto;

    @Column(name = "tarjeta_ultimos4", nullable = false, length = 4)
    private String tarjetaUltimos4;

    @Column(name = "tarjeta_hash", nullable = false, length = 64)
    private String tarjetaHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPago estado;

    @Column(length = 200)
    private String motivo;

    @Column(name = "codigo_autorizacion", length = 20)
    private String codigoAutorizacion;

    @Column(nullable = false)
    private Instant fecha;

    protected Pago() {
    }

    public Pago(Long ordenId, String usuarioId, String clienteEmail, BigDecimal monto, String tarjetaUltimos4,
                String tarjetaHash, EstadoPago estado, String motivo, String codigoAutorizacion, Instant fecha) {
        this.ordenId = ordenId;
        this.usuarioId = usuarioId;
        this.clienteEmail = clienteEmail;
        this.monto = monto;
        this.tarjetaUltimos4 = tarjetaUltimos4;
        this.tarjetaHash = tarjetaHash;
        this.estado = estado;
        this.motivo = motivo;
        this.codigoAutorizacion = codigoAutorizacion;
        this.fecha = fecha;
    }

    public Long getId() { return id; }
    public Long getOrdenId() { return ordenId; }
    public String getUsuarioId() { return usuarioId; }
    public String getClienteEmail() { return clienteEmail; }
    public BigDecimal getMonto() { return monto; }
    public String getTarjetaUltimos4() { return tarjetaUltimos4; }
    public String getTarjetaHash() { return tarjetaHash; }
    public EstadoPago getEstado() { return estado; }
    public String getMotivo() { return motivo; }
    public String getCodigoAutorizacion() { return codigoAutorizacion; }
    public Instant getFecha() { return fecha; }
}

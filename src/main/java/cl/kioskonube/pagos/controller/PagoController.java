package cl.kioskonube.pagos.controller;

import cl.kioskonube.pagos.domain.EstadoPago;
import cl.kioskonube.pagos.dto.AlertaResponse;
import cl.kioskonube.pagos.dto.PagoRequest;
import cl.kioskonube.pagos.dto.PagoResponse;
import cl.kioskonube.pagos.service.PagoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/pagos")
public class PagoController {

    private final PagoService service;

    public PagoController(PagoService service) {
        this.service = service;
    }

    /** 201 aprobado · 402 rechazado por el emisor · 429 bloqueado por antifraude */
    @PostMapping
    public ResponseEntity<PagoResponse> pagar(@Valid @RequestBody PagoRequest request, @AuthenticationPrincipal Jwt jwt) {
        PagoResponse pago = service.procesar(request, jwt.getSubject());
        HttpStatus status = switch (pago.estado()) {
            case APROBADO -> HttpStatus.CREATED;
            case RECHAZADO -> HttpStatus.PAYMENT_REQUIRED;
            case RECHAZADO_FRAUDE -> HttpStatus.TOO_MANY_REQUESTS;
        };
        return ResponseEntity.status(status).body(pago);
    }

    @GetMapping
    public List<PagoResponse> listar(@RequestParam(required = false) @Positive Long ordenId, @AuthenticationPrincipal Jwt jwt) {
        return service.listar(ordenId, jwt.getSubject());
    }

    @GetMapping("/alertas")
    public List<AlertaResponse> alertas() {
        return service.alertas();
    }
}

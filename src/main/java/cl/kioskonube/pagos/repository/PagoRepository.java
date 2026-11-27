package cl.kioskonube.pagos.repository;

import cl.kioskonube.pagos.domain.Pago;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    List<Pago> findByOrdenIdOrderByIdDesc(Long ordenId);

    List<Pago> findByUsuarioIdOrderByIdDesc(String usuarioId);
}

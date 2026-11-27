package cl.kioskonube.pagos.repository;

import cl.kioskonube.pagos.domain.AlertaFraude;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertaFraudeRepository extends JpaRepository<AlertaFraude, Long> {

    List<AlertaFraude> findTop50ByOrderByIdDesc();
}

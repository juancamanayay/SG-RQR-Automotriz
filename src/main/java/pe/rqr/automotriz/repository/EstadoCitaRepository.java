package pe.rqr.automotriz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.rqr.automotriz.model.EstadoCita;

public interface EstadoCitaRepository extends JpaRepository<EstadoCita, String> {
}

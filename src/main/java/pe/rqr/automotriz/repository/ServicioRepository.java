package pe.rqr.automotriz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.rqr.automotriz.model.Servicio;

public interface ServicioRepository extends JpaRepository<Servicio, Integer> {
}

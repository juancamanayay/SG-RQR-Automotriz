package pe.rqr.automotriz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.rqr.automotriz.model.Ciudad;

public interface CiudadRepository extends JpaRepository<Ciudad, Integer> {
}

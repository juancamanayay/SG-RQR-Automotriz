package pe.rqr.automotriz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.rqr.automotriz.model.Vehiculo;

public interface VehiculoRepository extends JpaRepository<Vehiculo, Integer> {
}

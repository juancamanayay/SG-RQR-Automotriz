package pe.rqr.automotriz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.rqr.automotriz.model.Cita;

import java.util.List;

public interface CitaRepository extends JpaRepository<Cita, Integer> {

    boolean existsByCliente_IdCliente(Integer idCliente);

    boolean existsByServicio_IdServicio(Integer idServicio);

    boolean existsByVehiculo_IdVehiculo(Integer idVehiculo);

    /** Citas de un cliente (para su portal). */
    List<Cita> findByCliente_IdClienteOrderByFechaDescHoraDesc(Integer idCliente);
}

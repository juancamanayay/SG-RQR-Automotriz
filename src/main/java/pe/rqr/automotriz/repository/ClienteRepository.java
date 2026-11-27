package pe.rqr.automotriz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.rqr.automotriz.model.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Integer> {
}

package pe.rqr.automotriz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.rqr.automotriz.model.Usuario;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByDni(String dni);

    Optional<Usuario> findByUsuarioIgnoreCase(String usuario);

    boolean existsByCliente_IdCliente(Integer idCliente);

    Optional<Usuario> findFirstByCliente_IdCliente(Integer idCliente);
}

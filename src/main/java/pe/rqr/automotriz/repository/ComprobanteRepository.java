package pe.rqr.automotriz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.rqr.automotriz.model.Comprobante;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ComprobanteRepository extends JpaRepository<Comprobante, Integer> {

    Optional<Comprobante> findByCita_IdCita(Integer idCita);

    boolean existsByCita_IdCita(Integer idCita);

    List<Comprobante> findByCita_IdCitaIn(Collection<Integer> idsCita);

    /** Ventas del más reciente al más antiguo. */
    List<Comprobante> findAllByOrderByIdComprobanteDesc();

    /** Último correlativo emitido de una serie (0 si todavía no hay). */
    @Query("select coalesce(max(c.numero), 0) from Comprobante c where c.serie = :serie")
    Integer ultimoNumero(@Param("serie") String serie);

    @Query("select coalesce(sum(c.total), 0) from Comprobante c")
    BigDecimal totalVendido();
}

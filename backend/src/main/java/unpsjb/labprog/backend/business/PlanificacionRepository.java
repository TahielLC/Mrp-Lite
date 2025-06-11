package unpsjb.labprog.backend.business;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import unpsjb.labprog.backend.model.Planificacion;

public interface PlanificacionRepository extends JpaRepository<Planificacion, Integer> {

    /**
     * Recupera todas las planificaciones de un pedido y un taller dado,
     * sin necesidad de que Equipo tenga campo 'taller'.
     */
    @Query("""
                SELECT p
                FROM Planificacion p
                JOIN p.equipo e
                JOIN Taller t
                  JOIN t.equipos te
                WHERE p.pedido.id   = :pedidoId
                  AND t.id          = :tallerId
                  AND te            = e
                ORDER BY p.inicio
            """)
    List<Planificacion> findByPedidoAndTaller(
            @Param("pedidoId") Long pedidoId,
            @Param("tallerId") Long tallerId);

}

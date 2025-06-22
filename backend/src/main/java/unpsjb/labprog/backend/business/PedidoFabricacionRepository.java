package unpsjb.labprog.backend.business;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import unpsjb.labprog.backend.model.Estado;
import unpsjb.labprog.backend.model.PedidoFabricacion;

public interface PedidoFabricacionRepository extends JpaRepository<PedidoFabricacion, Long> {

    /**
     * Devuelve todos los pedidos cuyo estado NO es PLANIFICADO.
     */
    List<PedidoFabricacion> findByEstadoPedidoNot(Estado estado);

    long countByEstadoPedidoNot(Estado estado);
}

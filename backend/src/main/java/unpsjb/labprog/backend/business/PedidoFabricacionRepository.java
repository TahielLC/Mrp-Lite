package unpsjb.labprog.backend.business;

import org.springframework.data.jpa.repository.JpaRepository;

import unpsjb.labprog.backend.model.PedidoFabricacion;

public interface PedidoFabricacionRepository extends JpaRepository<PedidoFabricacion, Long> {

    // // El campo “fechaEntrega” asumo que es un LocalDate o String con formato ISO
    // // en la entidad PedidoFabricacion; si es LocalDate, ajustá el tipo.
    // Optional<PedidoFabricacion> findByClientesCuitAndFechaEntrega(String cuit,
    // LocalDate fechaEntrega);
}

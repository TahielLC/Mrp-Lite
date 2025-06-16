package unpsjb.labprog.backend.business;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import unpsjb.labprog.backend.model.Estado;
import unpsjb.labprog.backend.model.PedidoFabricacion;

@Service
public class PedidoFabricacionService {
    @Autowired
    PedidoFabricacionRepository repository;

    public List<PedidoFabricacion> findAll() {
        List<PedidoFabricacion> result = new ArrayList<>();
        repository.findAll().forEach(e -> result.add(e));
        return result;
    }

    public PedidoFabricacion findById(long id) {
        return repository.findById(id).orElse(null);
    }

    public Page<PedidoFabricacion> findByPage(int page, int size) {
        return repository.findAll(PageRequest.of(page, size));
    }

    @Transactional
    public PedidoFabricacion save(PedidoFabricacion e) {
        e.setEstadoPedido(Estado.PENDIENTE);
        return repository.save(e);
    }

    // public PedidoFabricacion findByClienteCuitAndFechaEntrega(Long cuit, String
    // fechaIso) {
    // LocalDate fecha = LocalDate.parse(fechaIso); // parsea “2023-05-29” a
    // LocalDate
    // return repository
    // .findByClientesCuitAndFechaEntrega(cuit.toString(), fecha)
    // .orElse(null);
    // }

}

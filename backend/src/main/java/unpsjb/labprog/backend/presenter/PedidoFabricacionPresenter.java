package unpsjb.labprog.backend.presenter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import unpsjb.labprog.backend.Response;
import unpsjb.labprog.backend.business.PedidoFabricacionService;
import unpsjb.labprog.backend.model.PedidoFabricacion;

@RestController
@RequestMapping("pedidos")
public class PedidoFabricacionPresenter {

    @Autowired
    PedidoFabricacionService service;

    @RequestMapping(method = RequestMethod.GET)
    public ResponseEntity<Object> findAll() {
        return Response.ok(service.findAll());
    }

    @RequestMapping(value = "/page", method = RequestMethod.GET)
    public ResponseEntity<Object> findByPage(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Response.ok(service.findByPage(page, size));
    }

    @RequestMapping(method = RequestMethod.POST)
    public ResponseEntity<Object> create(@RequestBody PedidoFabricacion aPedidoFabricacion) {
        // Si trae un ID no nulo, rechazamos la creación
        if (aPedidoFabricacion.getId() != null) {
            return Response.notFound(
                    "Está intentando crear un PedidoFabricacion con un id ya definido.");
        }

        // Guardamos y devolvemos OK
        PedidoFabricacion saved = service.save(aPedidoFabricacion);
        return Response.ok(
                saved,
                "Pedido de fabricación generado correctamente");
    }

}

package unpsjb.labprog.backend.presenter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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

    /**
     * Obtiene un pedido por su ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Object> getPedido(@PathVariable Long id) {
        PedidoFabricacion pedido = service.findById(id);
        if (pedido.getId() == null) {
            return Response.notFound(
                    "Pedido no existe");
        }
        return Response.ok(pedido);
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
    /*
     * // ——————————————————————————————————————————————————————————————
     * // 1) GET por ID: /pedidos/{id}
     * // ——————————————————————————————————————————————————————————————
     * 
     * @RequestMapping(value = "/{id}", method = RequestMethod.GET)
     * public ResponseEntity<Object> findById(@PathVariable("id") Long id) {
     * PedidoFabricacion pedido = service.findById(id);
     * if (pedido == null) {
     * return Response.notFound("Pedido con id " + id + " no existe");
     * }
     * return Response.ok(pedido);
     * }
     * 
     * // ——————————————————————————————————————————————————————————————
     * // 2) GET por CUIT y fechaEntrega: /pedidos/cliente/{cuit}/fecha/{fecha}
     * //
     * // El step de Cucumber espera algo como:
     * // GET /pedidos/cliente/1000000001/fecha/2023-05-29
     * // donde “fecha” se envía en formato yyyy-MM-dd.
     * // ——————————————————————————————————————————————————————————————
     * 
     * @RequestMapping(value = "/cliente/{cuit}/fecha/{fecha}", method =
     * RequestMethod.GET)
     * public ResponseEntity<Object> findByClienteAndFecha(
     * 
     * @PathVariable("cuit") Long cuit,
     * 
     * @PathVariable("fecha") String fecha) {
     * // Asumo que tu servicio tiene un método que filtra por cliente.cuit y por
     * // fechaEntrega
     * PedidoFabricacion pedido = service
     * .findByClienteCuitAndFechaEntrega(cuit, fecha);
     * if (pedido == null) {
     * return Response.notFound(
     * "No existe pedido para el cliente con CUIT=" + cuit +
     * " y fechaEntrega=" + fecha);
     * }
     * return Response.ok(pedido);
     * }
     */
}

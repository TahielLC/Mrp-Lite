package unpsjb.labprog.backend.presenter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import unpsjb.labprog.backend.Response;
import unpsjb.labprog.backend.business.PlanificacionService;
import unpsjb.labprog.backend.business.ProductoNotFoundException;
import unpsjb.labprog.backend.model.PedidoFabricacion;
import unpsjb.labprog.backend.model.Planificacion;

@RestController
@RequestMapping("/planificacion")
@CrossOrigin(origins = "http://localhost:4200")
public class PlanificacionPresenter {

    @Autowired
    PlanificacionService service;

    @RequestMapping(method = RequestMethod.GET)
    public ResponseEntity<Object> findAll() {
        return Response.ok(service.findAll());
    }

    /**
     * GET /planificacion/pedido/{pedidoId}/taller/{tallerId}
     * Devuelve las planificaciones ya creadas para ese pedido y taller.
     */
    @RequestMapping(value = "/pedido/{pedidoId}/taller/{tallerId}", method = RequestMethod.GET)
    public ResponseEntity<Object> getPlanificacionesDePedido(
            @PathVariable Long pedidoId,
            @PathVariable Long tallerId) {
        try {
            List<Planificacion> planis = service.findByPedidoAndTaller(pedidoId, tallerId);
            return Response.ok(planis, "Planificaciones obtenidas correctamente");
        } catch (RuntimeException ex) {
            return Response.error(null, ex.getMessage());
        }
    }

    /**
     * Planifica un producto en un taller a partir de una fecha base.
     * 
     * @param productoId ID del producto
     * @param tallerId   ID del taller
     * @param fechaBase  en formato dd/MM/yyyy
     */
    /**
     * Planifica un producto en un taller a partir de una fecha base.
     */
    @RequestMapping(value = "/producto/{productoId}/taller/{tallerId}", method = RequestMethod.POST)
    public ResponseEntity<Object> planificar(
            @PathVariable Integer productoId,
            @PathVariable Long tallerId,
            @RequestParam("fechaBase") @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate fechaBase) {
        try {
            // Convertir LocalDate a LocalDateTime a medianoche
            LocalDateTime inicioGlobal = fechaBase.atStartOfDay();
            List<Planificacion> planificaciones = service
                    .planificarProductoEnTaller(productoId, tallerId, inicioGlobal);
            return Response.ok(planificaciones,
                    "Producto planificado pronta entrega en taller correctamente");
        } catch (ProductoNotFoundException ex) {
            return Response.notImplemented("El producto no existe");
        } catch (RuntimeException ex) {
            return Response.error(null, ex.getMessage());
        }
    }

    /**
     * Planificación de un pedido de fabricación (PE) en un taller,
     * generando todas las Planificacion necesarias a partir de fecha base.
     * 
     * Ejemplo de URL:
     * POST /planificacion/pedido/123/taller/45?fechaBase=29/05/2025
     */
    @RequestMapping(value = "/pedido/{pedidoId}/taller/{tallerId}", method = RequestMethod.POST)
    public ResponseEntity<Object> planificarPedido(
            @PathVariable Long pedidoId,
            @PathVariable Long tallerId,
            @RequestParam("fechaBase") @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate fechaBase) {
        try {
            // Creamos un objeto mínimo con el ID para pasar al servicio
            PedidoFabricacion pedidoParam = new PedidoFabricacion();
            pedidoParam.setId(pedidoId);

            // Convertimos la fecha base a LocalDateTime a medianoche
            LocalDateTime inicioGlobal = fechaBase.atStartOfDay();

            // Llamamos al algoritmo de planificación de pedido
            List<Planificacion> resultados = service
                    .planificarPedidoEnTaller(pedidoParam, tallerId, inicioGlobal);

            // Devolvemos la lista y mensaje de éxito
            return Response.ok(
                    resultados,
                    "Producto planificado pronta entrega en taller correctamente");
        }

        catch (RuntimeException ex) {
            // Cualquier otro fallo
            return Response.error(null, ex.getMessage());
        }
    }
}

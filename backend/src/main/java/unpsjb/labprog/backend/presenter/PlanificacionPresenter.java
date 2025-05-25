package unpsjb.labprog.backend.presenter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import unpsjb.labprog.backend.Response;
import unpsjb.labprog.backend.business.PlanificacionService;
import unpsjb.labprog.backend.business.ProductoNotFoundException;
import unpsjb.labprog.backend.model.Planificacion;

@RestController
@RequestMapping("/planificacion")
public class PlanificacionPresenter {

    @Autowired
    PlanificacionService service;

    @RequestMapping(method = RequestMethod.GET)
    public ResponseEntity<Object> findAll() {
        return Response.ok(service.findAll());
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
}

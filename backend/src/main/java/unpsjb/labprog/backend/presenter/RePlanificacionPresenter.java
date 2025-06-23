package unpsjb.labprog.backend.presenter;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import unpsjb.labprog.backend.Response;

import unpsjb.labprog.backend.business.RePlanificacionService;

@RestController
@RequestMapping("/replanificacion")
public class RePlanificacionPresenter {
        @Autowired
        private RePlanificacionService replanSvc;

        /**
         * 
         * Replanifica todos los pedidos pendientes en modo Pronta Entrega (PE)
         */
        @RequestMapping(value = "/pe", method = RequestMethod.POST)
        public ResponseEntity<Object> replanificarTodosPE(
                        @RequestParam("fechaBase") @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate fechaBase) {

                LocalDateTime inicio = fechaBase.atStartOfDay();
                RePlanificacionService.ReplanificacionResultado res = replanSvc.replanificarTodosPendientesPE(inicio);

                return Response.ok(res,
                                String.format("Replanificación PE completada: %d éxitos, %d no-planificables",
                                                res.getReplanificados(), res.getNoPlanificables()));
        }

        /**
         * Replanifica todos los pedidos pendientes en modo EDF (reverse-forward)
         * Usa las fechas de entrega individuales de cada pedido
         */
        @RequestMapping(value = "/edf", method = RequestMethod.POST)
        public ResponseEntity<Object> replanificarTodosEDF(
                        @RequestParam("fechaEntrega") @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate fechaEntrega) {

                LocalDateTime entregaDefault = fechaEntrega.atStartOfDay();
                RePlanificacionService.ReplanificacionResultado res = replanSvc
                                .replanificarTodosPendientesEDF(entregaDefault);

                return Response.ok(res,
                                String.format("Replanificación EDF completada: %d éxitos, %d no-planificables",
                                                res.getReplanificados(), res.getNoPlanificables()));
        }

        // /**
        // * POST /replanificacion/pedido/{pedidoId}
        // * Replanifica un único pedido en modo Pronta Entrega (PE),
        // * intentando en todos los talleres aptos hasta que encaje.
        // */
        // @RequestMapping(value = "/pedido/{pedidoId}", method = RequestMethod.POST)
        // public ResponseEntity<Object> replanificarPedidoPE(
        // @PathVariable Long pedidoId,
        // @RequestParam("fechaBase") @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate
        // fechaBase) {
        // // Validamos existencia
        // if (!pedidoRepo.existsById(pedidoId)) {
        // return Response.notFound("Pedido " + pedidoId + " no existe");
        // }
        // LocalDateTime inicio = fechaBase.atStartOfDay();
        // RePlanificacionService.ReplanificacionResultado res =
        // replanSvc.replanificarPedido(pedidoId, inicio);
        // return Response.ok(res,
        // String.format("Pedido %d replanificado PE: %d éxitos, %d no-planificables",
        // pedidoId, res.getReplanificados(), res.getNoPlanificables()));
        // }

        // /**
        // * POST /replanificacion/pedido/{pedidoId}/late
        // * Replanifica un único pedido en modo EDF (reverse‐forward).
        // */
        // @RequestMapping(value = "/pedido/{pedidoId}/late", method =
        // RequestMethod.POST)
        // public ResponseEntity<Object> replanificarPedidoEDF(
        // @PathVariable Long pedidoId,
        // @RequestParam("fechaEntrega") @DateTimeFormat(pattern = "dd/MM/yyyy")
        // LocalDate fechaEntrega) {
        // if (!pedidoRepo.existsById(pedidoId)) {
        // return Response.notFound("Pedido " + pedidoId + " no existe");
        // }
        // LocalDateTime entregaStart = fechaEntrega.atStartOfDay();
        // RePlanificacionService.ReplanificacionResultado res =
        // replanSvc.replanificarPedidoLate(pedidoId, entregaStart);
        // return Response.ok(res,
        // String.format("Pedido %d replanificado EDF: %d éxitos, %d no-planificables",
        // pedidoId, res.getReplanificados(), res.getNoPlanificables()));
        // }
        // /**
        // * POST /replanificacion?fechaBase=dd/MM/yyyy
        // */
        // @PostMapping
        // public ResponseEntity<Object> replanificar(
        // @RequestParam("fechaBase") @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate
        // fechaBase) {

        // // 1) Conteo rápido de pendientes
        // long pendientes = pedidoRepo.countByEstadoPedidoNot(Estado.PLANIFICADO);
        // if (pendientes == 0) {
        // // No hay nada que replanificar
        // return Response.ok(
        // null,
        // "No hay pedidos pendientes para replanificar");
        // }

        // // 2) Si hay > 0, lanzamos la replanificación
        // LocalDateTime inicio = fechaBase.atStartOfDay();
        // ReplanificacionResultado resultado =
        // replanSvc.replanificarPendientes(inicio);

        // return Response.ok(
        // resultado,
        // String.format(
        // "Replanificación completada: %d éxitos, %d no-planificables",
        // resultado.getReplanificados(),
        // resultado.getNoPlanificables()));
        // }
}

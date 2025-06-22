package unpsjb.labprog.backend.business;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.logging.Logger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import unpsjb.labprog.backend.model.Estado;
import unpsjb.labprog.backend.model.PedidoFabricacion;
import unpsjb.labprog.backend.model.Taller;

@Service
public class RePlanificacionService {

    private static final Logger log = Logger.getLogger(RePlanificacionService.class.getName());
    @Autowired
    private PedidoFabricacionRepository pedidoRepo;

    @Autowired
    private PlanificacionService planificacionService;

    @Autowired
    private TallerService tallerSvc;

    /**
     * Replanifica todos los pedidos que aún no estén en estado PLANIFICADO,
     * intentando en cada taller apto hasta lograrlo - modo PE.
     */
    @Transactional
    public ReplanificacionResultado replanificarTodosPendientesPE(LocalDateTime fechaBase) {
        List<PedidoFabricacion> pendientes = pedidoRepo.findByEstadoPedidoNot(Estado.PLANIFICADO);
        int exitos = 0, fallidos = 0;

        for (PedidoFabricacion pedido : pendientes) {
            boolean ok = false;
            try {
                Long productoId = pedido.getProductos().getId();
                List<Taller> talleres = tallerSvc.findTalleresParaProducto(productoId);

                for (Taller t : talleres) {
                    try {
                        // intenta planificar en este taller - modo PE
                        planificacionService.planificarPedidoEnTaller(pedido, t.getId(), fechaBase);
                        // si no lanza excepción, marcamos éxito
                        pedido.setEstadoPedido(Estado.PLANIFICADO);
                        pedidoRepo.save(pedido);
                        log.info("Pedido " + pedido.getId() + " replanificado PE en taller " + t.getCodigo());
                        exitos++;
                        ok = true;
                        break;
                    } catch (Exception e) {
                        log.warning("No cupo en taller " + t.getCodigo() +
                                " para pedido " + pedido.getId() + " (PE): " + e.getMessage());
                    }
                }

                if (!ok) {
                    pedido.setEstadoPedido(Estado.NO_PLANIFICABLE);
                    pedidoRepo.save(pedido);
                    fallidos++;
                    log.info("Pedido " + pedido.getId() + " sigue no-planificable (PE)");
                }

            } catch (Exception ex) {
                // error inesperado: marcamos fallido
                pedido.setEstadoPedido(Estado.NO_PLANIFICABLE);
                pedidoRepo.save(pedido);
                fallidos++;
                log.severe("Error replanificando pedido " + pedido.getId() + " (PE): " + ex.getMessage());
            }
        }

        return new ReplanificacionResultado(exitos, fallidos);
    }

    /**
     * Replanifica todos los pedidos que aún no estén en estado PLANIFICADO,
     * intentando en cada taller apto hasta lograrlo - modo EDF.
     * Usa la fecha de entrega de cada pedido individual.
     */
    @Transactional
    public ReplanificacionResultado replanificarTodosPendientesEDF(LocalDateTime fechaBaseDefault) {
        List<PedidoFabricacion> pendientes = pedidoRepo.findByEstadoPedidoNot(Estado.PLANIFICADO);
        int exitos = 0, fallidos = 0;

        for (PedidoFabricacion pedido : pendientes) {
            boolean ok = false;
            try {
                Long productoId = pedido.getProductos().getId();
                List<Taller> talleres = tallerSvc.findTalleresParaProducto(productoId);

                // Para EDF, usar la fecha de entrega del pedido si existe, sino la fecha base
                LocalDateTime fechaEntrega;
                if (pedido.getFecha_entrega() != null) {
                    // Convertir java.util.Date a LocalDateTime
                    fechaEntrega = pedido.getFecha_entrega().toInstant()
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime();
                } else {
                    fechaEntrega = fechaBaseDefault;
                }

                for (Taller t : talleres) {
                    try {
                        // intenta planificar en este taller - modo EDF
                        planificacionService.planificarPedidoLateEnTaller(pedido, t.getId(), fechaEntrega);
                        // si no lanza excepción, marcamos éxito
                        pedido.setEstadoPedido(Estado.PLANIFICADO);
                        pedidoRepo.save(pedido);
                        log.info("Pedido " + pedido.getId() + " replanificado EDF en taller " + t.getCodigo());
                        exitos++;
                        ok = true;
                        break;
                    } catch (Exception e) {
                        log.warning("No cupo en taller " + t.getCodigo() +
                                " para pedido " + pedido.getId() + " (EDF): " + e.getMessage());
                    }
                }

                if (!ok) {
                    pedido.setEstadoPedido(Estado.NO_PLANIFICABLE);
                    pedidoRepo.save(pedido);
                    fallidos++;
                    log.info("Pedido " + pedido.getId() + " sigue no-planificable (EDF)");
                }

            } catch (Exception ex) {
                // error inesperado: marcamos fallido
                pedido.setEstadoPedido(Estado.NO_PLANIFICABLE);
                pedidoRepo.save(pedido);
                fallidos++;
                log.severe("Error replanificando pedido " + pedido.getId() + " (EDF): " + ex.getMessage());
            }
        }

        return new ReplanificacionResultado(exitos, fallidos);
    }

    // @Transactional
    // public ReplanificacionResultado replanificarPedido(Long pedidoId,
    // LocalDateTime fechaBase) {
    // // simplemente envolver la lógica existente de replanificarPendientes pero
    // para
    // // un único pedido
    // PedidoFabricacion pedido = pedidoRepo.findById(pedidoId)
    // .orElseThrow(() -> new RuntimeException("Pedido no existe"));
    // // llamo internamente a planificarPedidoEnTaller con todos los talleres
    // return doSinglePedido(pedido, fechaBase, false);
    // }

    // @Transactional
    // public ReplanificacionResultado replanificarPedidoLate(Long pedidoId,
    // LocalDateTime fechaEntrega) {
    // PedidoFabricacion pedido = pedidoRepo.findById(pedidoId)
    // .orElseThrow(() -> new RuntimeException("Pedido no existe"));
    // return doSinglePedido(pedido, fechaEntrega, true);
    // }

    // private ReplanificacionResultado doSinglePedido(
    // PedidoFabricacion pedido,
    // LocalDateTime fecha,
    // boolean lateMode) {
    // int exitos = 0, fallidos = 0;
    // Long productoId = pedido.getProductos().getId();
    // List<Taller> talleres = tallerSvc.findTalleresParaProducto(productoId);

    // for (Taller t : talleres) {
    // try {
    // if (lateMode) {
    // planificacionService.planificarPedidoLateEnTaller(pedido, t.getId(), fecha);
    // } else {
    // planificacionService.planificarPedidoEnTaller(pedido, t.getId(), fecha);
    // }
    // pedido.setEstadoPedido(Estado.PLANIFICADO);
    // pedidoRepo.save(pedido);
    // exitos++;
    // break;
    // } catch (Exception e) {
    // // intento en siguiente taller
    // }
    // }
    // if (exitos == 0) {
    // pedido.setEstadoPedido(Estado.NO_PLANIFICABLE);
    // pedidoRepo.save(pedido);
    // fallidos++;
    // }
    // return new ReplanificacionResultado(exitos, fallidos);
    // }
    // /**
    // * Replanifica todos los pedidos que aún no estén en estado PLANIFICADO,
    // * intentando en cada taller apto hasta lograrlo.
    // */
    // @Transactional
    // public ReplanificacionResultado replanificarPendientes(LocalDateTime
    // fechaBase) {
    // List<PedidoFabricacion> pendientes =
    // pedidoRepo.findByEstadoPedidoNot(Estado.PLANIFICADO);
    // int exitos = 0, fallidos = 0;

    // for (PedidoFabricacion pedido : pendientes) {
    // boolean ok = false;
    // try {
    // Long productoId = pedido.getProductos().getId();
    // List<Taller> talleres = tallerSvc.findTalleresParaProducto(productoId);

    // for (Taller t : talleres) {
    // try {
    // // intenta planificar en este taller
    // planificacionService.planificarPedidoEnTaller(pedido, t.getId(), fechaBase);
    // // si no lanza excepción, marcamos éxito
    // pedido.setEstadoPedido(Estado.PLANIFICADO);
    // pedidoRepo.save(pedido);
    // log.info("Pedido " + pedido.getId() + " replanificado en taller " +
    // t.getCodigo());
    // exitos++;
    // ok = true;
    // break;
    // } catch (Exception e) {
    // log.warning("No cupo en taller " + t.getCodigo() +
    // " para pedido " + pedido.getId() + ": " + e.getMessage());
    // }
    // }

    // if (!ok) {
    // pedido.setEstadoPedido(Estado.NO_PLANIFICABLE);
    // pedidoRepo.save(pedido);
    // fallidos++;
    // log.info("Pedido " + pedido.getId() + " sigue no-planificable");
    // }

    // } catch (Exception ex) {
    // // error inesperado: marcamos fallido
    // pedido.setEstadoPedido(Estado.NO_PLANIFICABLE);
    // pedidoRepo.save(pedido);
    // fallidos++;
    // log.severe("Error replanificando pedido " + pedido.getId() + ": " +
    // ex.getMessage());
    // }
    // }

    // return new ReplanificacionResultado(exitos, fallidos);
    // }

    public static class ReplanificacionResultado {
        private final int replanificados;
        private final int noPlanificables;

        public ReplanificacionResultado(int r, int n) {
            this.replanificados = r;
            this.noPlanificables = n;
        }

        public int getReplanificados() {
            return replanificados;
        }

        public int getNoPlanificables() {
            return noPlanificables;
        }
    }
}

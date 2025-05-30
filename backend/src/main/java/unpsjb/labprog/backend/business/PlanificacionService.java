package unpsjb.labprog.backend.business;

import java.sql.Timestamp;

//import java.sql.Time;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import unpsjb.labprog.backend.model.Equipo;
import unpsjb.labprog.backend.model.Hueco;
import unpsjb.labprog.backend.model.PedidoFabricacion;
import unpsjb.labprog.backend.model.Planificacion;
import unpsjb.labprog.backend.model.Producto;
import unpsjb.labprog.backend.model.Taller;
import unpsjb.labprog.backend.model.Tarea;

@Service
public class PlanificacionService {

    @Autowired
    private PlanificacionRepository planifRepo;

    @Autowired
    private ProductoRepository productoRepo;

    @Autowired
    private TallerRepository tallerRepo;

    @Autowired
    private PedidoFabricacionRepository pedidoRepo;

    public List<Planificacion> findAll() {
        List<Planificacion> result = new ArrayList<>();
        planifRepo.findAll().forEach(e -> result.add(e));
        return result;
    }

    public Planificacion findById(int id) {
        return planifRepo.findById(id).orElse(null);
    }

    public Page<Planificacion> findByPage(int page, int size) {
        return planifRepo.findAll(PageRequest.of(page, size));
    }

    @Transactional
    public Planificacion save(Planificacion e) {
        return planifRepo.save(e);
    }

    /**
     * Genera y guarda la planificación de un producto en un taller,
     * empezando en la fecha indicada.
     */
    @Transactional
    public List<Planificacion> planificarProductoEnTaller(
            Integer productoId,
            Long tallerId,
            LocalDateTime inicioGlobal) {
        // 1) Cargar el Producto (y con él, sus Tareas)
        Producto producto = productoRepo.findById(productoId)
                .orElseThrow(() -> new ProductoNotFoundException(
                        "exepcion el producto con id " + productoId + "no encontrado"));

        // 2) Extraer y ordenar las tareas
        List<Tarea> tareas = new ArrayList<>(producto.getTareas());
        tareas.sort(Comparator.comparingInt(Tarea::getOrden));

        // 3) Cargar el Taller y sus Equipos
        Taller taller = tallerRepo.findById(tallerId)
                .orElseThrow(() -> new RuntimeException("Taller no encontrado"));
        List<Equipo> equipos = new ArrayList<>(taller.getEquipos());

        // 4) Calcular planificaciones
        List<Planificacion> planificaciones = calcularPlanificaciones(tareas, equipos, inicioGlobal);

        // 5) Persistir y devolver
        return planifRepo.saveAll(planificaciones);
    }

    /**
     * Algoritmo de asignación de tareas a equipos con fechas de inicio/fin.
     */
    private List<Planificacion> calcularPlanificaciones(
            List<Tarea> tareas,
            List<Equipo> equipos,
            LocalDateTime inicioGlobal) {
        // Map<Equipo, cuándo queda libre>
        Map<Equipo, LocalDateTime> disponible = new HashMap<>();
        equipos.forEach(e -> disponible.put(e, inicioGlobal));
        LocalDateTime lastFinish = inicioGlobal;

        List<Planificacion> resultado = new ArrayList<>();
        tareas.sort(Comparator.comparingInt(Tarea::getOrden));

        for (Tarea tarea : tareas) {
            // 1) Filtrar candidatos
            List<Equipo> candidatos = equipos.stream()
                    .filter(e -> e.getTipoEquipo().getId() == tarea.getTipoEquipo().getId())
                    .collect(Collectors.toList());
            if (candidatos.isEmpty()) {
                throw new RuntimeException("No hay equipos de tipo " + tarea.getTipoEquipo().getNombre());
            }

            // 2) Seleccionar el equipo que termine más pronto
            Equipo mejor = null;
            LocalDateTime mejorStart = null, mejorFinish = null;
            long tiempoMin = tarea.getTiempo();

            for (Equipo e : candidatos) {
                LocalDateTime freeAt = disponible.get(e);
                LocalDateTime start = freeAt.isAfter(lastFinish) ? freeAt : lastFinish;
                long dur = (long) Math.ceil((double) tiempoMin / e.getCapacidad());
                LocalDateTime finish = start.plusMinutes(dur);

                if (mejor == null || finish.isBefore(mejorFinish)) {
                    mejor = e;
                    mejorStart = start;
                    mejorFinish = finish;
                }
            }

            // 3) Crear planificación
            Planificacion p = new Planificacion();
            p.setEquipo(mejor);
            p.setTarea(tarea);
            p.setInicio(Timestamp.valueOf(mejorStart));
            p.setFin(Timestamp.valueOf(mejorFinish));
            resultado.add(p);

            // 4) Actualizar estados
            disponible.put(mejor, mejorFinish);
            lastFinish = mejorFinish;
        }

        return resultado;
    }

    @Transactional
    public List<Planificacion> planificarPedidoEnTaller(
            PedidoFabricacion pedidoParam,
            Long tallerId,
            LocalDateTime fechaBase) {
        Logger logger = Logger.getLogger(getClass().getName());

        // 1) Validaciones y carga de entidades

        // 1) Recupero el pedido de la BBDD en una nueva variable
        PedidoFabricacion pedido = pedidoRepo.findById(pedidoParam.getId())
                .orElseThrow(() -> new RuntimeException("Pedido no existe"));

        Taller taller = tallerRepo.findById(tallerId)
                .orElseThrow(() -> new RuntimeException("Taller no existe"));

        // 2) Descomponer el pedido en tareas (multiplicando por cantidad)
        Producto producto = pedido.getProductos();

        Tarea plantilla = producto.getTareas().stream()
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Producto sin tareas"));

        List<Tarea> tareas = IntStream.range(0, pedido.getCantidad())
                .mapToObj(i -> plantilla)
                .collect(Collectors.toList());

        // 3) Calcular huecos
        List<Equipo> equipos = new ArrayList<>(taller.getEquipos());

        Map<Long, List<Hueco>> huecosPorEquipo = HuecoManager.getInstance().calcularHuecosEquipos(equipos, fechaBase);

        // → Aquí solo listamos los huecos
        logger.info("=== Lista de huecos iniciales por equipo ===");
        huecosPorEquipo.forEach((eqId, huecos) -> {
            logger.info("Equipo " + eqId + ":");
            huecos.forEach(h -> {
                logger.info("  [" + h.getInicio() + " – " + h.getFin() + "]");
            });
        });
        logger.info("============================================");

        // 4) Asignar cada tarea al mejor hueco disponible
        List<Planificacion> resultado = new ArrayList<>();
        for (Tarea tarea : tareas) {
            // 4.1) Filtrar sólo huecos de equipos del tipo requerido
            List<Hueco> candidatos = huecosPorEquipo.values().stream()
                    .flatMap(List::stream)
                    .filter(h -> h.getEquipo().getTipoEquipo()
                            .equals(tarea.getTipoEquipo()))
                    .collect(Collectors.toList());
            if (candidatos.isEmpty()) {
                // No hay hueco para esta tarea: la "saltamos"
                logger.info("No se planifica la tarea '" + tarea.getNombre() + "' porque no hay huecos disponibles.");
                continue; // pasa a la siguiente tarea sin exception
            }
            // 4.2) Para cada hueco, comprueba si cabe la tarea en él
            Hueco mejorHueco = null;
            LocalDateTime mejorFinish = null;
            for (Hueco h : candidatos) {
                long durMinutos = (long) Math.ceil(
                        (double) tarea.getTiempo() / h.getEquipo().getCapacidad());
                LocalDateTime start = h.getInicio();
                LocalDateTime finish = start.plusMinutes(durMinutos);
                if (finish.isBefore(h.getFin())) {
                    if (mejorHueco == null || finish.isBefore(mejorFinish)) {
                        mejorHueco = h;
                        mejorFinish = finish;
                    }
                }

            }
            if (mejorHueco == null) {
                throw new RuntimeException("No cabe la tarea "
                        + tarea.getNombre() + " en ningún hueco.");
            }

            // 4.3) Crear la Planificacion
            Planificacion p = new Planificacion();
            p.setEquipo(mejorHueco.getEquipo());
            p.setTarea(tarea);
            p.setInicio(Timestamp.valueOf(mejorHueco.getInicio()));
            p.setFin(Timestamp.valueOf(mejorFinish));
            p.setPedido(pedido);
            resultado.add(p);

            // 4.4) Actualizar el hueco utilizado:
            // - Si quedó espacio antes de la tarea, fregmentarlo
            // - Si quedó espacio después, crear un nuevo hueco
            List<Hueco> list = huecosPorEquipo.get(mejorHueco.getEquipo().getId());
            list.remove(mejorHueco);
            if (mejorHueco.getInicio().isBefore(p.getInicio().toLocalDateTime())) {
                list.add(new Hueco(
                        mejorHueco.getEquipo(),
                        mejorHueco.getInicio(),
                        p.getInicio().toLocalDateTime()));
            }
            if (mejorFinish.isBefore(mejorHueco.getFin())) {
                list.add(new Hueco(
                        mejorHueco.getEquipo(),
                        mejorFinish,
                        mejorHueco.getFin()));
            }
        }

        // 5) Persistir y devolver
        return planifRepo.saveAll(resultado);
    }

}

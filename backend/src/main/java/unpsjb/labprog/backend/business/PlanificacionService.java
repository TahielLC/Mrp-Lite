package unpsjb.labprog.backend.business;

import java.sql.Timestamp;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import unpsjb.labprog.backend.model.Equipo;
import unpsjb.labprog.backend.model.Estado;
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
    @Autowired
    private TallerService tallerSvc;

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
     * Recupera planificaciones ya generadas para un pedido y un taller.
     */
    public List<Planificacion> findByPedidoAndTaller(Long pedidoId, Long tallerId) {
        return planifRepo.findByPedidoAndTaller(pedidoId, tallerId);
    }

    /**
     * Genera y guarda la planificación de un producto en un taller,
     * empezando en la fecha indicada.
     * Primer algoritmo de planificacion sin contemplar la cantidad Prontra Entrega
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
                LocalDateTime start = lastFinish;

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

    // Para pronta entrega con multiples talleres a planificar
    @Transactional
    public List<Planificacion> planificarPedidoEnTaller(
            PedidoFabricacion pedidoParam,
            Long tallerIdInicial,
            LocalDateTime fechaBase) {

        Logger logger = Logger.getLogger(getClass().getName());

        // 1) Cargo pedido y lista de talleres aptos (incluye el inicial)
        PedidoFabricacion pedido = pedidoRepo.findById(pedidoParam.getId())
                .orElseThrow(() -> new RuntimeException("Pedido no existe"));
        Long productoId = pedido.getProductos().getId();
        List<Taller> talleres = tallerSvc.findTalleresParaProducto(productoId);

        // 2) Descompongo tareas duplicadas por unidad
        List<Tarea> tareasBase = pedido.getProductos().getTareas().stream()
                .sorted(Comparator.comparingInt(Tarea::getOrden))
                .collect(Collectors.toList());
        // int tareasPorUnidad = tareasBase.size();
        List<Tarea> pendientes = new ArrayList<>();
        for (int u = 0; u < pedido.getCantidad(); u++) {
            pendientes.addAll(tareasBase);
        }
        logger.info("Total tareas pendientes: " + pendientes.size());

        // 3) Calculo huecos globales (todos los talleres) entre pedido y entrega
        LocalDateTime inicioPedido = pedido.getFecha_pedido().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate().atStartOfDay();
        LocalDateTime finEntrega = pedido.getFecha_entrega().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate().atTime(LocalTime.MAX);

        List<Equipo> todosEquipos = talleres.stream()
                .flatMap(t -> t.getEquipos().stream())
                .collect(Collectors.toList());
        Map<Long, List<Hueco>> huecosGlobales = HuecoManager.getInstance()
                .calcularHuecosEquipos(todosEquipos, inicioPedido, finEntrega);

        List<Planificacion> resultado = new ArrayList<>();

        // 4) Recorro talleres en orden: intento agendar ahí todas las tareas que queden
        for (Taller t : talleres) {
            if (pendientes.isEmpty())
                break;

            // 4.1) Extraigo sólo los huecos de este taller
            Map<Long, List<Hueco>> huecosEsteTaller = new HashMap<>();
            for (Equipo e : t.getEquipos()) {
                huecosEsteTaller.put(e.getId(), huecosGlobales.get(e.getId()));
            }

            // 4.2) Llamo al helper forward que agenda tanto como pueda en estos huecos
            List<Planificacion> agendadas = planificarEnHuecos(
                    pedido,
                    pendientes,
                    new ArrayList<>(t.getEquipos()),
                    huecosEsteTaller,
                    inicioPedido // <--- aquí pasas la fecha base
            );
            // 4.3) Quito de pendientes las que sí entraron
            Set<Long> idsAgendadas = agendadas.stream()
                    .map(p -> p.getTarea().getId()).collect(Collectors.toSet());
            pendientes.removeIf(tarea -> idsAgendadas.contains(tarea.getId()));

            // 4.4) Actualizo los huecosGlobales con los huecos modificados
            huecosEsteTaller.forEach(huecosGlobales::put);

            resultado.addAll(agendadas);
            logger.info("Después de taller “" + t.getCodigo() + "”, tareas restantes: " + pendientes.size());
        }

        // 5) Persisto y actualizo estado del pedido
        List<Planificacion> guardadas = planifRepo.saveAll(resultado);
        pedido.setEstadoPedido(pendientes.isEmpty()
                ? Estado.PLANIFICADO
                : Estado.NO_PLANIFICABLE);
        pedidoRepo.save(pedido);

        return guardadas;
    }

    /**
     * Agenda tantas tareas como quepan en los huecos dados, en modo forward.
     *
     * @param pedido               el pedido para setear en cada Planificacion
     * @param tareasPendientes     lista ordenada de tareas aún sin asignar
     * @param equipos              equipos disponibles en este taller
     * @param huecosPorEquipoLocal huecos (in/out) limitados a estos equipos;
     *                             se recortan a medida que se usan
     * @return lista de Planificacion para las tareas que efectivamente cupieron
     */
    private List<Planificacion> planificarEnHuecos(
            PedidoFabricacion pedido,
            List<Tarea> tareasPendientes,
            List<Equipo> equipos,
            Map<Long, List<Hueco>> huecosPorEquipoLocal,
            LocalDateTime fechaBase) {

        int tareasPorUnidad = pedido.getProductos().getTareas().size();
        int cantidadUnidades = pedido.getCantidad();

        // 1) Arrancamos siempre en la fechaBase
        LocalDateTime inicioGlobal = fechaBase;

        List<LocalDateTime> lastFinishPorUnidad = new ArrayList<>();
        for (int u = 0; u < cantidadUnidades; u++) {
            lastFinishPorUnidad.add(inicioGlobal);
        }
        Map<Equipo, LocalDateTime> lastFinishPorEquipo = new HashMap<>();
        equipos.forEach(e -> lastFinishPorEquipo.put(e, inicioGlobal));

        Equipo[] equipoPorPos = new Equipo[tareasPorUnidad];
        List<Planificacion> resultado = new ArrayList<>();
        // 2) Bucle forward sobre tareasPendientes
        for (int i = 0; i < tareasPendientes.size(); i++) {
            Tarea tarea = tareasPendientes.get(i);

            int unidadIndex = i / tareasPorUnidad;
            int posEnUnidad = i % tareasPorUnidad;
            LocalDateTime unidadCursor = lastFinishPorUnidad.get(unidadIndex);

            // 2.1) Filtrar huecos candidatos
            List<Hueco> candidatos;
            if (unidadIndex == 0) {
                // desde cualquiera de los equipos
                candidatos = huecosPorEquipoLocal.values().stream()
                        .flatMap(List::stream)
                        .filter(h -> h.getEquipo().getTipoEquipo().equals(tarea.getTipoEquipo()))
                        .collect(Collectors.toList());
            } else {
                Equipo fijo = equipoPorPos[posEnUnidad];
                if (fijo == null)
                    continue;
                candidatos = huecosPorEquipoLocal.getOrDefault(fijo.getId(),
                        List.of()).stream()
                        .filter(h -> h.getEquipo().getTipoEquipo().equals(tarea.getTipoEquipo()))
                        .collect(Collectors.toList());
            }

            // 2.2) Buscar el hueco que termine más pronto
            Hueco mejorHueco = null;
            LocalDateTime bestStart = null, bestFinish = null;
            for (Hueco h : candidatos) {
                Equipo eq = h.getEquipo();
                long dur = (long) Math.ceil((double) tarea.getTiempo() / eq.getCapacidad());

                // start = max(h.inicio, unidadCursor, dispoEquipo)
                LocalDateTime start = h.getInicio().isAfter(unidadCursor)
                        ? h.getInicio()
                        : unidadCursor;
                LocalDateTime dispoEq = lastFinishPorEquipo.get(eq);
                if (dispoEq.isAfter(start))
                    start = dispoEq;

                LocalDateTime finish = start.plusMinutes(dur);
                if (!finish.isAfter(h.getFin()) &&
                        (mejorHueco == null || finish.isBefore(bestFinish))) {
                    mejorHueco = h;
                    bestStart = start;
                    bestFinish = finish;
                }
            }

            // 2.3) Si cupo, crear Planificacion y recortar hueco
            if (mejorHueco != null) {
                Planificacion p = new Planificacion();
                p.setPedido(pedido);
                p.setTarea(tarea);
                p.setEquipo(mejorHueco.getEquipo());
                p.setInicio(Timestamp.valueOf(bestStart));
                p.setFin(Timestamp.valueOf(bestFinish));
                resultado.add(p);

                // Recortar hueco
                List<Hueco> lista = huecosPorEquipoLocal.get(mejorHueco.getEquipo().getId());
                lista.remove(mejorHueco);
                if (mejorHueco.getInicio().isBefore(bestStart)) {
                    lista.add(new Hueco(mejorHueco.getEquipo(),
                            mejorHueco.getInicio(), bestStart));
                }
                if (bestFinish.isBefore(mejorHueco.getFin())) {
                    lista.add(new Hueco(mejorHueco.getEquipo(),
                            bestFinish, mejorHueco.getFin()));
                }

                // Actualizar disponibilidad
                lastFinishPorUnidad.set(unidadIndex, bestFinish);
                lastFinishPorEquipo.put(mejorHueco.getEquipo(), bestFinish);

                // Registrar equipo para reuso en la misma posición de unidad
                if (unidadIndex == 0) {
                    equipoPorPos[posEnUnidad] = mejorHueco.getEquipo();
                }
            }
            // Si no cupo, simplemente salta a la siguiente tarea pendiente
        }

        return resultado;
    }

    // planificar EDF
    @Transactional
    public List<Planificacion> planificarPedidoLateEnTaller(
            PedidoFabricacion pedidoParam,
            Long tallerId,
            LocalDateTime fechaEntrega) {

        // 1) Cargar pedido y taller
        PedidoFabricacion pedido = pedidoRepo.findById(pedidoParam.getId())
                .orElseThrow(() -> new RuntimeException("Pedido no existe"));

        Taller taller = tallerRepo.findById(tallerId)
                .orElseThrow(() -> new RuntimeException("Taller no existe"));

        // 2) Preparar lista de tareas repetidas por unidad
        List<Tarea> tareasBase = pedido.getProductos().getTareas().stream()
                .sorted(Comparator.comparingInt(Tarea::getOrden))
                .collect(Collectors.toList());
        int tareasPorUnidad = tareasBase.size();
        int cantidadUnidades = pedido.getCantidad();
        List<Tarea> tareas = new ArrayList<>();
        for (int u = 0; u < cantidadUnidades; u++) {
            tareas.addAll(tareasBase);
        }

        // 3) Calcular huecos libres desde la fecha de pedido
        LocalDateTime pedidoFechaInicio = pedido.getFecha_pedido().toInstant()
                .atZone(ZoneId.systemDefault()).toLocalDate().atStartOfDay();

        List<Equipo> equipos = new ArrayList<>(taller.getEquipos());

        Map<Long, List<Hueco>> huecosPorEquipo = HuecoManager.getInstance()
                .calcularHuecosEquipos(equipos, pedidoFechaInicio, fechaEntrega);
        // 4) Estructuras de control inverso
        // 4.1) Para cada unidad, el límite máximo de inicio = fechaEntrega
        List<LocalDateTime> lastStartPorUnidad = new ArrayList<>();
        for (int u = 0; u < cantidadUnidades; u++) {
            lastStartPorUnidad.add(fechaEntrega);
        }
        // 4.2) Para cada equipo, límite máximo de inicio = fechaEntrega
        Map<Equipo, LocalDateTime> lastStartPorEquipo = new HashMap<>();
        equipos.forEach(e -> lastStartPorEquipo.put(e, fechaEntrega));

        List<Planificacion> resultado = new ArrayList<>();

        // 5) Iterar tareas en orden inverso por unidad
        for (int u = cantidadUnidades - 1; u >= 0; u--) {
            for (int pos = tareasPorUnidad - 1; pos >= 0; pos--) {
                int i = u * tareasPorUnidad + pos;
                Tarea tarea = tareas.get(i);

                LocalDateTime unidadLimit = lastStartPorUnidad.get(u);

                // 5.1) Filtrar huecos de equipos del tipo requerido
                List<Hueco> candidatos = huecosPorEquipo.values().stream()
                        .flatMap(List::stream)
                        .filter(h -> h.getEquipo().getTipoEquipo().equals(tarea.getTipoEquipo()))
                        .collect(Collectors.toList());

                Hueco mejorHueco = null;
                LocalDateTime mejorStart = null;
                LocalDateTime mejorFinish = null;

                // 5.2) Buscar hueco que deje el start más tarde posible
                for (Hueco h : candidatos) {
                    Equipo eq = h.getEquipo();
                    long durMinutos = (long) Math.ceil(
                            (double) tarea.getTiempo() / eq.getCapacidad());

                    // possibleFinish = min(h.fin, unidadLimit, lastStartPorEquipo)
                    LocalDateTime equipoLimit = lastStartPorEquipo.get(eq);
                    LocalDateTime possibleFinish = Stream.of(h.getFin(), unidadLimit, equipoLimit)
                            .min(LocalDateTime::compareTo)
                            .orElse(h.getFin());

                    LocalDateTime possibleStart = possibleFinish.minusMinutes(durMinutos);

                    if (!possibleStart.isBefore(h.getInicio())) {
                        if (mejorHueco == null || possibleStart.isAfter(mejorStart)) {
                            mejorHueco = h;
                            mejorStart = possibleStart;
                            mejorFinish = possibleFinish;
                        }
                    }
                }

                // 5.3) Crear Planificacion si cabe, o marcar “sin equipo” si no cabe
                Planificacion p = new Planificacion();
                p.setTarea(tarea);
                p.setPedido(pedido);

                if (mejorHueco == null) {
                    // No cabe → no asignamos equipo (queda null)
                } else {
                    Equipo equipoSeleccionado = mejorHueco.getEquipo();
                    p.setEquipo(equipoSeleccionado);
                    p.setInicio(Timestamp.valueOf(mejorStart));
                    p.setFin(Timestamp.valueOf(mejorFinish));

                    // Recortar hueco
                    List<Hueco> hues = huecosPorEquipo.get(equipoSeleccionado.getId());
                    hues.remove(mejorHueco);
                    if (mejorHueco.getInicio().isBefore(mejorStart)) {
                        hues.add(new Hueco(
                                equipoSeleccionado,
                                mejorHueco.getInicio(),
                                mejorStart));
                    }
                    if (mejorFinish.isBefore(mejorHueco.getFin())) {
                        hues.add(new Hueco(
                                equipoSeleccionado,
                                mejorFinish,
                                mejorHueco.getFin()));
                    }

                    // Actualizar topes
                    lastStartPorUnidad.set(u, mejorStart);
                    lastStartPorEquipo.put(equipoSeleccionado, mejorStart);
                }

                resultado.add(p);
            }
        }

        // 6) Persistir planificaciones
        List<Planificacion> guardadas = planifRepo.saveAll(resultado);

        // 7) Actualizar estado del pedido
        boolean todasPlanificadas = guardadas.stream()
                .allMatch(pl -> pl.getEquipo() != null);
        pedido.setEstadoPedido(todasPlanificadas ? Estado.PLANIFICADO : Estado.NO_PLANIFICABLE);
        pedidoRepo.save(pedido);

        return guardadas;
    }

}

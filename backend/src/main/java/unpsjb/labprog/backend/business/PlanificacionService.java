package unpsjb.labprog.backend.business;

import java.sql.Timestamp;

//import java.sql.Time;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.stream.Collectors;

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
     * Recupera planificaciones ya generadas para un pedido y un taller.
     */
    public List<Planificacion> findByPedidoAndTaller(Long pedidoId, Long tallerId) {
        return planifRepo.findByPedidoAndTaller(pedidoId, tallerId);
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

    @Transactional
    public List<Planificacion> planificarPedidoEnTaller(
            PedidoFabricacion pedidoParam,
            Long tallerId,
            LocalDateTime fechaBase) {

        Logger logger = Logger.getLogger(getClass().getName());

        // 1) Validaciones y carga de entidades
        PedidoFabricacion pedido = pedidoRepo.findById(pedidoParam.getId())
                .orElseThrow(() -> new RuntimeException("Pedido no existe"));

        Taller taller = tallerRepo.findById(tallerId)
                .orElseThrow(() -> new RuntimeException("Taller no existe"));

        Producto producto = pedido.getProductos();

        // 2) Descomponer el pedido en todas sus tareas, ordenadas por Tarea::orden
        List<Tarea> tareasBase = producto.getTareas()
                .stream()
                .sorted(Comparator.comparingInt(Tarea::getOrden))
                .collect(Collectors.toList());

        int tareasPorUnidad = tareasBase.size();
        int cantidadUnidades = pedido.getCantidad();

        // Construir la lista final “tareas”: primero todas de la unidad 1, luego unidad
        // 2, etc.
        List<Tarea> tareas = new ArrayList<>();
        for (int u = 0; u < cantidadUnidades; u++) {
            for (Tarea t : tareasBase) {
                tareas.add(t);
            }
        }

        logger.info("Total de tareas a planificar: " + tareas.size());
        // (Debe ser = cantidadUnidades * tareasPorUnidad)

        // 3) Calcular huecos iniciales por equipo, a partir de fechaBase
        List<Equipo> equipos = new ArrayList<>(taller.getEquipos());
        // Mapa: equipoId -> lista de Hueco (cada Hueco tiene inicio/fin, dentro de
        // LocalDateTime.MAX)
        Map<Long, List<Hueco>> huecosPorEquipo = HuecoManager.getInstance().calcularHuecosEquipos(equipos, fechaBase);

        logger.info("=== Huecos iniciales por equipo ===");
        huecosPorEquipo.forEach((eqId, listaHuecos) -> {
            String codigoEquipo = listaHuecos.isEmpty()
                    ? "(sin huecos para mostrar código)"
                    : listaHuecos.get(0).getEquipo().getCodigo();
            logger.info("Equipo ID=" + eqId + " (“" + codigoEquipo + "”):");
            listaHuecos.forEach(h -> {
                logger.info("   Hueco: [" + h.getInicio() + " – " + h.getFin() +
                        "] en “" + h.getEquipo().getCodigo() + "”");
            });
        });
        logger.info("====================================");

        // 4) Preparar lista de Planificacion(final) y estructuras de seguimiento

        List<Planificacion> resultado = new ArrayList<>();

        // 4.1) lastFinishPorUnidad: para cada unidad, la hora en que terminó la última
        // tarea
        List<LocalDateTime> lastFinishPorUnidad = new ArrayList<>();
        for (int u = 0; u < cantidadUnidades; u++) {
            lastFinishPorUnidad.add(fechaBase);
        }

        // 4.2) lastFinishPorEquipo: para cada Equipo, la hora en que quedó libre la
        // última vez
        Map<Equipo, LocalDateTime> lastFinishPorEquipo = new HashMap<>();
        for (Equipo e : equipos) {
            lastFinishPorEquipo.put(e, fechaBase);
        }

        // 4.3) Para “forzar” que cada unidad 2,3,... use el mismo Equipo que usó unidad
        // 1:
        // Array de longitud tareasPorUnidad.
        // equipoPorPos[pos] = el Equipo que en unidad 1 ocupó la tarea en posición pos.
        Equipo[] equipoPorPos = new Equipo[tareasPorUnidad];
        // Todas las posiciones inicialmente null. Solo se llenan durante la unidadIndex
        // == 0.

        // 5) Asignar cada tarea (índice i) al mejor hueco disponible
        for (int i = 0; i < tareas.size(); i++) {
            Tarea tarea = tareas.get(i);

            // 5.1) Determinar a qué unidad (0-based) y a qué posición dentro de la unidad
            // pertenece
            int unidadIndex = i / tareasPorUnidad; // 0 para unidad 1, 1 para unidad 2, ...
            int posEnUnidad = i % tareasPorUnidad; // 0..(tareasPorUnidad-1)
            LocalDateTime lastFinishDeEstaUnidad = lastFinishPorUnidad.get(unidadIndex);

            // 5.2) Obtener la lista de Huecos Candidatos para esta tarea:
            // Si es la UNIDAD 1 (unidadIndex == 0), puede tomar cualquier Equipo del tipo
            // requerido.
            // Si es unidadIndex > 0, debe usar exactamente el Equipo que se guardó en
            // equipoPorPos[posEnUnidad].
            List<Hueco> candidatos;
            if (unidadIndex == 0) {
                // -> Filtrar todos los huecos de todos los equipos cuyo tipo coincida
                candidatos = huecosPorEquipo.values().stream()
                        .flatMap(List::stream)
                        .filter(h -> h.getEquipo().getTipoEquipo()
                                .equals(tarea.getTipoEquipo()))
                        .collect(Collectors.toList());
            } else {
                // -> Solo huecos del Equipo que se registró en la primera unidad
                Equipo equipoFijo = equipoPorPos[posEnUnidad];
                if (equipoFijo == null) {
                    throw new RuntimeException(
                            "Error interno: no se encontró Equipo para posEnUnidad=" + posEnUnidad);
                }
                List<Hueco> huecosEquipoFijo = huecosPorEquipo.get(equipoFijo.getId());
                if (huecosEquipoFijo == null) {
                    candidatos = Collections.emptyList();
                } else {
                    candidatos = huecosEquipoFijo.stream()
                            .filter(h -> h.getEquipo().getTipoEquipo()
                                    .equals(tarea.getTipoEquipo()))
                            .collect(Collectors.toList());
                }
            }

            if (candidatos.isEmpty()) {
                // No hay huecos válidos para esta tarea → no podemos planificarla
                logger.info("No se planifica la tarea ‘" + tarea.getNombre() +
                        "’ (unidad " + (unidadIndex + 1) +
                        ", pos=" + posEnUnidad + "), no hay huecos disponibles.");
                continue;
            }

            // 5.3) Dentro de esos candidatos, buscar el hueco que termine más pronto
            Hueco mejorHueco = null;
            LocalDateTime mejorStart = null;
            LocalDateTime mejorFinish = null;

            for (Hueco h : candidatos) {
                Equipo eq = h.getEquipo();

                // 5.3.1) Calcular duración en MINUTOS (ceil) usando tiempo / capacidad
                long durMinutos = (long) Math.ceil(
                        (double) tarea.getTiempo() / eq.getCapacidad());

                // 5.3.2) Calcular posibleStart = max( h.inicio, lastFinishDeEstaUnidad,
                // lastFinishPorEquipo(eq) )
                LocalDateTime posibleStart = h.getInicio().isAfter(lastFinishDeEstaUnidad)
                        ? h.getInicio()
                        : lastFinishDeEstaUnidad;

                LocalDateTime finEquipoPrevio = lastFinishPorEquipo.get(eq);
                if (finEquipoPrevio.isAfter(posibleStart)) {
                    posibleStart = finEquipoPrevio;
                }

                LocalDateTime posibleFinish = posibleStart.plusMinutes(durMinutos);

                // 5.3.3) Verificar que alcance dentro del hueco (es decir, posibleFinish ≤
                // h.fin)
                if (!posibleFinish.isAfter(h.getFin())) {
                    // Si cabe, comprobar si termina antes que el “mejorFinish” actual
                    if (mejorHueco == null || posibleFinish.isBefore(mejorFinish)) {
                        mejorHueco = h;
                        mejorStart = posibleStart;
                        mejorFinish = posibleFinish;
                    }
                }
            }

            if (mejorHueco == null) {
                throw new RuntimeException("No cabe la tarea ‘" +
                        tarea.getNombre() + "’ (unidad " + (unidadIndex + 1) +
                        ", pos=" + posEnUnidad + ") en ningún hueco válido.");
            }

            // 5.4) Crear la Planificacion con start=mejorStart, finish=mejorFinish
            Planificacion p = new Planificacion();
            p.setEquipo(mejorHueco.getEquipo());
            p.setTarea(tarea);
            p.setInicio(Timestamp.valueOf(mejorStart));
            p.setFin(Timestamp.valueOf(mejorFinish));
            p.setPedido(pedido);
            resultado.add(p);

            logger.info("Asignada tarea ‘" + tarea.getNombre() + "’ (unidad "
                    + (unidadIndex + 1) + ", pos=" + posEnUnidad + ") al equipo ‘"
                    + mejorHueco.getEquipo().getCodigo() +
                    "’, inicio=" + mejorStart + ", fin=" + mejorFinish);

            // 5.5) Actualizar huecos del equipo seleccionado: quitar ‘mejorHueco’ y agregar
            // pre / post huecos
            List<Hueco> listaHuecosEquipo = huecosPorEquipo.get(mejorHueco.getEquipo().getId());
            listaHuecosEquipo.remove(mejorHueco);

            // Si quedó espacio ANTES de mejorStart:
            if (mejorHueco.getInicio().isBefore(mejorStart)) {
                listaHuecosEquipo.add(new Hueco(
                        mejorHueco.getEquipo(),
                        mejorHueco.getInicio(),
                        mejorStart));
            }
            // Si quedó espacio DESPUÉS de mejorFinish:
            if (mejorFinish.isBefore(mejorHueco.getFin())) {
                listaHuecosEquipo.add(new Hueco(
                        mejorHueco.getEquipo(),
                        mejorFinish,
                        mejorHueco.getFin()));
            }

            logger.info("Después de asignar ‘" + tarea.getNombre() + "’ (unidad "
                    + (unidadIndex + 1) + "), huecos remanentes para equipo ‘" +
                    mejorHueco.getEquipo().getCodigo() + "’:");
            listaHuecosEquipo.forEach(h2 -> {
                logger.info("   Hueco restante: [" +
                        h2.getInicio() + " – " + h2.getFin() +
                        "] en “" + h2.getEquipo().getCodigo() + "”");
            });

            // 5.6) Actualizar lastFinish de unidad y de equipo
            lastFinishPorUnidad.set(unidadIndex, mejorFinish);
            lastFinishPorEquipo.put(mejorHueco.getEquipo(), mejorFinish);

            // 5.7) Si estamos en la UNIDAD 1 (unidadIndex == 0), registrar el Equipo
            // elegido
            // para que las unidades siguientes lo reusen en la misma posición.
            if (unidadIndex == 0) {
                equipoPorPos[posEnUnidad] = mejorHueco.getEquipo();
            }
        }

        // 6) Persistir y devolver todas las planificaciones
        return planifRepo.saveAll(resultado);
    }

}

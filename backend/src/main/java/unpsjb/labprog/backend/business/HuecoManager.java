package unpsjb.labprog.backend.business;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import unpsjb.labprog.backend.model.Equipo;
import unpsjb.labprog.backend.model.Hueco;
import unpsjb.labprog.backend.model.Planificacion;

public class HuecoManager {
    private static HuecoManager instancia;
    private Map<Long, List<Hueco>> cacheHuecos = new HashMap<>();

    private HuecoManager() {
    }

    public static synchronized HuecoManager getInstance() {
        if (instancia == null) {
            instancia = new HuecoManager();
        }
        return instancia;
    }

    /**
     * Calcula y devuelve los huecos libres de cada equipo en el taller.
     * 
     * @param equipos lista de equipos del taller.
     * @param hoy     fecha/hora de inicio ("now")
     * @return Mapa equipoId -> lista de Hueco
     */
    public Map<Long, List<Hueco>> calcularHuecosEquipos(
            List<Equipo> equipos, LocalDateTime hoy) {

        Map<Long, List<Hueco>> huecosPorEquipo = new HashMap<>();

        for (Equipo e : equipos) {
            // 1) Recoger planificaciones ya asignadas a este equipo, ordenadas por inicio
            List<Planificacion> planis = e.getPlanificaciones()
                    .stream()
                    .sorted(Comparator.comparing(Planificacion::getInicio))
                    .collect(Collectors.toList());

            List<Hueco> huecos = new ArrayList<>();
            LocalDateTime cursor = hoy;

            // 2) Entre cursor y cada planificacion, hay un hueco
            for (Planificacion p : planis) {
                /* esto es con Local date */
                // if (p.getInicio().isAfter(cursor)) {
                // huecos.add(new Hueco(e, cursor, p.getInicio()));
                // }
                // // adelanto cursor al final de esta tarea
                // cursor = p.getFin();
                LocalDateTime pInicio = p.getInicio().toLocalDateTime();
                LocalDateTime pFin = p.getFin().toLocalDateTime();
                // si hay hueco entre cursor y pInicio…
                if (pInicio.isAfter(cursor)) {
                    huecos.add(new Hueco(e, cursor, pInicio));
                }
                cursor = pFin;
            }

            // 3) Finalmente, un hueco "infinito" tras la última tarea
            huecos.add(new Hueco(e, cursor, LocalDateTime.MAX));
            huecosPorEquipo.put(e.getId(), huecos);
        }

        // cache opcional si se reutiliza varias veces
        cacheHuecos.clear();
        cacheHuecos.putAll(huecosPorEquipo);
        return huecosPorEquipo;
    }

    /** Recupera del cache o recalcula si no existe */
    public List<Hueco> getHuecosParaEquipo(Long equipoId) {
        return cacheHuecos.getOrDefault(equipoId, Collections.emptyList());
    }

}

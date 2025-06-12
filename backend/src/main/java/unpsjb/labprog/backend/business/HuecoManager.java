package unpsjb.labprog.backend.business;

import java.time.LocalDateTime;
import java.util.ArrayList;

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
     * Calcula huecos libres de cada equipo entre 'hoy' y 'fechaFin'.
     */
    public Map<Long, List<Hueco>> calcularHuecosEquipos(
            List<Equipo> equipos,
            LocalDateTime hoy,
            LocalDateTime fechaFin) {

        Map<Long, List<Hueco>> huecosPorEquipo = new HashMap<>();

        for (Equipo e : equipos) {
            List<Planificacion> planis = e.getPlanificaciones().stream()
                    .sorted(Comparator.comparing(Planificacion::getInicio))
                    .collect(Collectors.toList());

            List<Hueco> huecos = new ArrayList<>();
            // El cursor comienza en 'hoy' o antes si hay planis anteriores
            LocalDateTime cursor = hoy;
            if (!planis.isEmpty()) {
                LocalDateTime primeraInicio = planis.get(0).getInicio().toLocalDateTime();
                if (primeraInicio.isBefore(cursor)) {
                    cursor = primeraInicio;
                }
            }

            // Creamos huecos entre planis
            for (Planificacion p : planis) {
                LocalDateTime pInicio = p.getInicio().toLocalDateTime();
                LocalDateTime pFin = p.getFin().toLocalDateTime();

                if (pInicio.isAfter(cursor) && cursor.isBefore(fechaFin)) {
                    // Hueco [cursor, min(pInicio, fechaFin)]
                    LocalDateTime finHueco = pInicio.isBefore(fechaFin) ? pInicio : fechaFin;
                    huecos.add(new Hueco(e, cursor, finHueco));
                }
                if (pFin.isAfter(cursor)) {
                    cursor = pFin;
                }
                if (cursor.isAfter(fechaFin)) {
                    // Ya estamos más allá de la fechaFin: no más huecos
                    cursor = fechaFin;
                    break;
                }
            }

            // Residual: si cursor < fechaFin, hay un hueco final [cursor, fechaFin]
            if (cursor.isBefore(fechaFin)) {
                huecos.add(new Hueco(e, cursor, fechaFin));
            }

            huecosPorEquipo.put(e.getId(), huecos);
        }

        // (opcional) actualizar cache
        cacheHuecos.clear();
        cacheHuecos.putAll(huecosPorEquipo);
        return huecosPorEquipo;
    }

}
